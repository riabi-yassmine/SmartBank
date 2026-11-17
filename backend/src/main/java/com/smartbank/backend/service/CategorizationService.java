package com.smartbank.backend.service;

import com.smartbank.backend.entity.Category;
import com.smartbank.backend.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CategorizationService {

    private static final String OTHER = "Autres";

    // Première règle qui correspond au libellé gagne
    private static final Map<String, List<String>> RULES = new LinkedHashMap<>();

    static {
        RULES.put("Salaire", List.of("salaire", "prime"));
        RULES.put("Alimentation", List.of("carrefour", "monoprix", "geant", "courses", "supermarche",
                "epicerie", "boulangerie", "restaurant", "pizza"));
        RULES.put("Transport", List.of("taxi", "bolt", "uber", "louage", "sncft", "transtu", "metro",
                "essence", "parking"));
        RULES.put("Loisirs", List.of("cinema", "netflix", "spotify", "concert", "sport", "jeux"));
        RULES.put("Santé", List.of("pharmacie", "clinique", "medecin", "hopital", "laboratoire", "dentiste"));
        RULES.put("Factures", List.of("steg", "sonede", "ooredoo", "telecom", "internet", "loyer", "facture"));
        RULES.put("Éducation", List.of("ecole", "universite", "librairie", "formation", "inscription", "cours "));
    }

    private final CategoryRepository categoryRepository;

    public CategorizationService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // US09 : retourne la catégorie selon le libellé de la transaction
    public Category categorize(String label) {
        String text = normalize(label);
        for (Map.Entry<String, List<String>> rule : RULES.entrySet()) {
            for (String keyword : rule.getValue()) {
                if (text.contains(keyword)) {
                    return find(rule.getKey());
                }
            }
        }
        return find(OTHER);
    }

    private Category find(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new IllegalStateException("Catégorie introuvable : " + name));
    }

    // minuscules et sans accents
    private String normalize(String value) {
        return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}