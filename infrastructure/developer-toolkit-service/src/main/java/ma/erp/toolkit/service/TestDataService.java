package ma.erp.toolkit.service;

import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateTestDataRequest;
import ma.erp.toolkit.dto.response.TestDataResponse;
import ma.erp.toolkit.model.FieldDefinition;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Service de génération de données de test.
 * Produit des jeux de données réalistes pour les tests et le développement.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class TestDataService {

    private static final Random RANDOM = new Random();

    private static final List<String> FIRST_NAMES = List.of(
            "Mohammed", "Fatima", "Ahmed", "Khadija", "Youssef", "Aicha",
            "Omar", "Zineb", "Hassan", "Meriem", "Rachid", "Samira"
    );

    private static final List<String> LAST_NAMES = List.of(
            "Alami", "Bennani", "Chraibi", "Doukkali", "El Fassi", "Gharbi",
            "Hajji", "Idrissi", "Jazouli", "Kettani", "Lahlou", "Mansouri"
    );

    private static final List<String> CITIES = List.of(
            "Casablanca", "Rabat", "Marrakech", "Fès", "Tanger", "Agadir",
            "Meknès", "Oujda", "Kénitra", "Tétouan"
    );

    /**
     * Génère des données de test pour une entité.
     *
     * @param request la requête avec les champs et le nombre d'enregistrements
     * @return TestDataResponse avec les données générées
     */
    public TestDataResponse generateTestData(GenerateTestDataRequest request) {
        log.info("Generating {} test records for entity: {}", request.getCount(), request.getEntityName());

        List<Map<String, Object>> records = new ArrayList<>();
        List<String> sqlInserts = new ArrayList<>();
        String tableName = toSnakeCase(request.getEntityName()) + "s";

        for (int i = 0; i < request.getCount(); i++) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("id", UUID.randomUUID().toString());

            for (FieldDefinition field : request.getFields()) {
                record.put(field.getName(), generateValue(field, i));
            }

            records.add(record);
            sqlInserts.add(generateInsertSQL(tableName, record));
        }

        return TestDataResponse.builder()
                .entityName(request.getEntityName())
                .recordCount(records.size())
                .records(records)
                .sqlInserts(sqlInserts)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Génère une valeur aléatoire pour un champ.
     */
    private Object generateValue(FieldDefinition field, int index) {
        String name = field.getName().toLowerCase();
        String type = field.getType();

        // Valeurs intelligentes basées sur le nom du champ
        if (name.contains("email")) return "user" + index + "@erp-isicod.ma";
        if (name.contains("phone") || name.contains("tel")) return "+212 6" + String.format("%08d", RANDOM.nextInt(100000000));
        if (name.contains("firstname") || name.contains("prenom")) return randomFrom(FIRST_NAMES);
        if (name.contains("lastname") || name.contains("nom")) return randomFrom(LAST_NAMES);
        if (name.contains("city") || name.contains("ville")) return randomFrom(CITIES);
        if (name.contains("address") || name.contains("adresse")) return RANDOM.nextInt(200) + " Rue " + randomFrom(LAST_NAMES) + ", " + randomFrom(CITIES);
        if (name.contains("status") || name.contains("statut")) return randomFrom(List.of("ACTIVE", "INACTIVE", "PENDING"));
        if (name.contains("numero") || name.contains("number")) return "NUM-" + String.format("%06d", index + 1);
        if (name.contains("ice")) return String.format("%015d", RANDOM.nextLong(999999999999999L));
        if (name.contains("code")) return type.equalsIgnoreCase("String") ? "CODE-" + (index + 1) : index + 1;

        // Valeurs basées sur le type
        return switch (type.toLowerCase()) {
            case "string" -> field.getName() + "_" + (index + 1);
            case "integer", "int" -> RANDOM.nextInt(1000);
            case "long" -> (long) RANDOM.nextInt(100000);
            case "double" -> Math.round(RANDOM.nextDouble() * 10000.0) / 100.0;
            case "bigdecimal" -> Math.round(RANDOM.nextDouble() * 100000.0) / 100.0;
            case "boolean" -> RANDOM.nextBoolean();
            case "localdate" -> LocalDate.now().minusDays(RANDOM.nextInt(365)).toString();
            case "localdatetime" -> LocalDateTime.now().minusHours(RANDOM.nextInt(8760)).toString();
            case "uuid" -> UUID.randomUUID().toString();
            default -> "value_" + index;
        };
    }

    private String generateInsertSQL(String tableName, Map<String, Object> record) {
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(tableName).append(" (");
        StringBuilder values = new StringBuilder(") VALUES (");

        boolean first = true;
        for (var entry : record.entrySet()) {
            if (!first) {
                sql.append(", ");
                values.append(", ");
            }
            sql.append(toSnakeCase(entry.getKey()));
            if (entry.getValue() instanceof String) {
                values.append("'").append(entry.getValue()).append("'");
            } else if (entry.getValue() == null) {
                values.append("NULL");
            } else {
                values.append(entry.getValue());
            }
            first = false;
        }
        values.append(");");
        return sql.append(values).toString();
    }

    private String toSnakeCase(String str) {
        return str.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

    @SuppressWarnings("unchecked")
    private <T> T randomFrom(List<T> list) {
        return list.get(RANDOM.nextInt(list.size()));
    }
}
