package com.smartbank.backend.service;

import com.smartbank.backend.dto.AnomalyReportDto;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.Category;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.TransactionRepository;
import com.smartbank.backend.repository.UserRepository;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// US25 / US26 : appel du module IA Python et fonctionnement sans lui
class AnomalyServiceTest {

    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final AccountRepository accountRepository = mock(AccountRepository.class);

    private final Account account = TestData.account(TestData.user(1), "1000.00");
    private final Category food = TestData.category(2, "Alimentation");
    private final Transaction normal = TestData.tx(1, account, TransactionType.DEPENSE, "80.00", LocalDate.now(), food);
    private final Transaction unusual = TestData.tx(2, account, TransactionType.DEPENSE, "900.00", LocalDate.now(), food);

    private HttpServer server;

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // Faux service Python : signale la transaction 2
    private String startFakeAi(AtomicReference<String> receivedBody) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/anomalies/detect", exchange -> {
            receivedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            respond(exchange, """
                    [{"id":1,"suspicious":false,"score":0.1,"reason":null},
                     {"id":2,"suspicious":true,"score":0.9,"reason":"Montant 11,3 fois supérieur"}]""");
        });
        server.createContext("/anomalies/evaluation", exchange -> respond(exchange, """
                {"method":"Isolation Forest","users":200,"transactions":30000,"anomalies":900,
                 "alerts":1000,"precision":0.88,"recall":0.99,"f1":0.93}"""));
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private static void respond(com.sun.net.httpserver.HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    @Test
    void flagsTransactionsReturnedByTheModel() throws IOException {
        AtomicReference<String> body = new AtomicReference<>();
        AnomalyService service = new AnomalyService(transactionRepository, userRepository, accountRepository,
                startFakeAi(body), 2000);
        when(transactionRepository.findByAccountUserIdAndSyncedTrue(1L)).thenReturn(List.of(normal, unusual));
        when(transactionRepository.findSuspiciousByUser(1L)).thenReturn(List.of(unusual));

        AnomalyReportDto report = service.report(1L);

        assertThat(body.get()).contains("\"category\":\"Alimentation\"").contains("\"type\":\"DEPENSE\"");
        assertThat(unusual.isSuspicious()).isTrue();
        assertThat(unusual.getAnomalyReason()).contains("11,3");
        assertThat(normal.isSuspicious()).isFalse();
        assertThat(report.modelAvailable()).isTrue();
        assertThat(report.precision()).isEqualTo(0.88);
        assertThat(report.recall()).isEqualTo(0.99);
        assertThat(report.notice()).contains("à vérifier").contains("pas une confirmation de fraude");
        assertThat(report.transactions()).extracting("id").containsExactly(2L);
    }

    @Test
    void keepsWorkingWhenThePythonServiceIsDown() {
        // Port 9 : aucun service n'y répond
        AnomalyService service = new AnomalyService(transactionRepository, userRepository, accountRepository,
                "http://127.0.0.1:9", 500);
        unusual.setSuspicious(true);
        when(transactionRepository.findByAccountUserIdAndSyncedTrue(1L)).thenReturn(List.of(normal, unusual));
        when(transactionRepository.findSuspiciousByUser(1L)).thenReturn(List.of(unusual));

        assertThat(service.analyzeUser(1L)).isFalse();

        AnomalyReportDto report = service.report(1L);
        assertThat(report.modelAvailable()).isFalse();
        assertThat(report.notice()).contains("indisponible");
        assertThat(report.precision()).isNull();
        // Les dernières alertes connues restent affichées
        assertThat(report.transactions()).hasSize(1);
        assertThat(unusual.isSuspicious()).isTrue();
    }
}
