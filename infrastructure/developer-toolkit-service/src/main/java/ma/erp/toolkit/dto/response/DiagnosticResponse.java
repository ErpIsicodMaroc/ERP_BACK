package ma.erp.toolkit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Réponse de diagnostic système.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosticResponse {

    private String status; // HEALTHY, DEGRADED, UNHEALTHY

    private Map<String, Object> systemInfo;

    private List<String> availableServices;

    private List<String> warnings;

    private List<String> errors;

    private Long uptimeMs;
}
