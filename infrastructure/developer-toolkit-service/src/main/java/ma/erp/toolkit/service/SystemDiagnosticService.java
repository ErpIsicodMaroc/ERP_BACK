package ma.erp.toolkit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.response.DiagnosticResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.RuntimeMXBean;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service de diagnostic système.
 * Fournit des informations sur l'état du service et de l'environnement.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemDiagnosticService {

    @Value("${spring.application.name:developer-toolkit-service}")
    private String applicationName;

    @Value("${server.port:8096}")
    private int serverPort;

    /**
     * Exécute un diagnostic complet du système.
     *
     * @return DiagnosticResponse avec toutes les informations système
     */
    public DiagnosticResponse runDiagnostics() {
        log.info("Running system diagnostics...");

        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();

        Map<String, Object> systemInfo = new LinkedHashMap<>();
        systemInfo.put("serviceName", applicationName);
        systemInfo.put("servicePort", serverPort);
        systemInfo.put("javaVersion", System.getProperty("java.version"));
        systemInfo.put("javaVendor", System.getProperty("java.vendor"));
        systemInfo.put("osName", System.getProperty("os.name"));
        systemInfo.put("osArch", System.getProperty("os.arch"));
        systemInfo.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        systemInfo.put("heapMemoryUsedMb", memory.getHeapMemoryUsage().getUsed() / (1024 * 1024));
        systemInfo.put("heapMemoryMaxMb", memory.getHeapMemoryUsage().getMax() / (1024 * 1024));
        systemInfo.put("heapMemoryFreePercent", calculateFreeHeapPercent(memory));
        systemInfo.put("nonHeapMemoryUsedMb", memory.getNonHeapMemoryUsage().getUsed() / (1024 * 1024));
        systemInfo.put("timestamp", LocalDateTime.now().toString());

        List<String> availableServices = List.of(
                "EntityGeneratorService",
                "DtoGeneratorService",
                "RepositoryGeneratorService",
                "ServiceGeneratorService",
                "ControllerGeneratorService",
                "MapperGeneratorService",
                "TestGeneratorService",
                "LiquibaseGeneratorService",
                "CodeValidatorService",
                "SwaggerGeneratorService",
                "PostmanCollectionService",
                "TestDataService"
        );

        List<String> warnings = new ArrayList<>();
        long heapUsedPercent = 100 - calculateFreeHeapPercent(memory);
        if (heapUsedPercent > 80) {
            warnings.add("High memory usage: " + heapUsedPercent + "% of heap used");
        }

        String status = warnings.isEmpty() ? "HEALTHY" : "DEGRADED";

        DiagnosticResponse response = DiagnosticResponse.builder()
                .status(status)
                .systemInfo(systemInfo)
                .availableServices(availableServices)
                .warnings(warnings)
                .errors(List.of())
                .uptimeMs(runtime.getUptime())
                .build();

        log.info("System diagnostics completed: status={}", status);
        return response;
    }

    private long calculateFreeHeapPercent(MemoryMXBean memory) {
        long used = memory.getHeapMemoryUsage().getUsed();
        long max = memory.getHeapMemoryUsage().getMax();
        if (max <= 0) return 0;
        return ((max - used) * 100) / max;
    }
}
