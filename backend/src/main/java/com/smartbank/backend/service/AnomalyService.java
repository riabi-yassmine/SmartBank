package com.smartbank.backend.service;

import com.smartbank.backend.dto.AnomalyReportDto;
import com.smartbank.backend.dto.TransactionDto;
import com.smartbank.backend.entity.Role;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.User;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.TransactionRepository;
import com.smartbank.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// US25 / US26 / US33 : détection des transactions inhabituelles par le module IA Python.
// Si le service Python est arrêté, l'application continue de fonctionner :
// les dernières alertes connues restent affichées.
@Service
public class AnomalyService {

    private static final Logger log = LoggerFactory.getLogger(AnomalyService.class);

    static final String NOTICE =
            "Ces transactions sont des alertes à vérifier : elles ne constituent pas une confirmation de fraude.";
    static final String UNAVAILABLE =
            "Le service d'analyse IA est momentanément indisponible : les dernières alertes connues sont affichées.";

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final RestClient client;

    private volatile Evaluation evaluation;

    public AnomalyService(TransactionRepository transactionRepository,
                          UserRepository userRepository,
                          AccountRepository accountRepository,
                          @Value("${app.ai.url}") String aiUrl,
                          @Value("${app.ai.timeout-ms:5000}") int timeoutMs) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);
        this.client = RestClient.builder().baseUrl(aiUrl).requestFactory(factory).build();
    }

    // Messages échangés avec le service Python
    record TxPayload(Long id, String type, BigDecimal amount, LocalDate date, String category) {
    }

    record DetectRequest(List<TxPayload> transactions) {
    }

    record Detection(Long id, boolean suspicious, double score, String reason) {
    }

    record Evaluation(String method, int users, int transactions, int anomalies, int alerts,
                      double precision, double recall, double f1) {
    }

    /** Analyse les transactions récupérées d'un utilisateur. Renvoie false si le service IA est injoignable. */
    @Transactional
    public boolean analyzeUser(Long userId) {
        List<Transaction> txs = transactionRepository.findByAccountUserIdAndSyncedTrue(userId);
        if (txs.isEmpty()) {
            return true;
        }

        List<TxPayload> payload = txs.stream()
                .map(t -> new TxPayload(t.getId(), t.getType().name(), t.getAmount(), t.getDate(),
                        t.getCategory().getName()))
                .toList();

        Detection[] detections;
        try {
            detections = client.post()
                    .uri("/anomalies/detect")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new DetectRequest(payload))
                    .retrieve()
                    .body(Detection[].class);
        } catch (RuntimeException e) {
            log.warn("Service IA injoignable, analyse des anomalies reportée : {}", e.getMessage());
            return false;
        }
        if (detections == null) {
            return false;
        }

        Map<Long, Detection> byId = Arrays.stream(detections)
                .collect(Collectors.toMap(Detection::id, Function.identity(), (a, b) -> a));
        for (Transaction t : txs) {
            Detection d = byId.get(t.getId());
            if (d == null) {
                continue;
            }
            t.setSuspicious(d.suspicious());
            t.setAnomalyScore(d.score());
            t.setAnomalyReason(d.suspicious() ? d.reason() : null);
        }
        return true;
    }

    /** Analyse tous les utilisateurs ayant au moins un compte. Renvoie false si le service IA est injoignable. */
    @Transactional
    public boolean analyzeAll() {
        for (User user : userRepository.findAll()) {
            if (user.getRole() != Role.USER || accountRepository.findByUserIdOrderByIdAsc(user.getId()).isEmpty()) {
                continue;
            }
            if (!analyzeUser(user.getId())) {
                return false;
            }
        }
        return true;
    }

    // US26 : liste des transactions à vérifier, avec la qualité du modèle (CDC 3.8)
    @Transactional
    public AnomalyReportDto report(Long userId) {
        boolean available = analyzeUser(userId);
        Evaluation ev = evaluation();

        List<TransactionDto> items = transactionRepository.findSuspiciousByUser(userId).stream()
                .map(TransactionDto::from)
                .toList();

        return new AnomalyReportDto(
                available,
                available ? NOTICE : UNAVAILABLE + " " + NOTICE,
                ev != null ? ev.method() : null,
                ev != null ? ev.precision() : null,
                ev != null ? ev.recall() : null,
                ev != null ? ev.f1() : null,
                ev != null
                        ? "Évalué sur " + ev.transactions() + " transactions fictives de " + ev.users()
                          + " utilisateurs, dont " + ev.anomalies() + " anomalies connues."
                        : "Évaluation indisponible.",
                items);
    }

    // Précision et rappel calculés par le module Python (mis en cache après le premier appel réussi)
    private Evaluation evaluation() {
        Evaluation cached = evaluation;
        if (cached != null) {
            return cached;
        }
        try {
            cached = client.get().uri("/anomalies/evaluation").retrieve().body(Evaluation.class);
            evaluation = cached;
            return cached;
        } catch (RuntimeException e) {
            log.warn("Évaluation du modèle IA indisponible : {}", e.getMessage());
            return null;
        }
    }
}
