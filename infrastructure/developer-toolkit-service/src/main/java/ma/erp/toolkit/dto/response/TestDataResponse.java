package ma.erp.toolkit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Réponse contenant les données de test générées.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestDataResponse {

    private String entityName;

    private Integer recordCount;

    private List<Map<String, Object>> records;

    private List<String> sqlInserts;

    private LocalDateTime generatedAt;
}
