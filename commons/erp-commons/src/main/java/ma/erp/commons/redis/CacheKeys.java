package ma.erp.commons.redis;

import java.util.UUID;

/**
 * Générateur de clés de cache standardisées.
 * Centralise la logique de création des clés pour maintenir la cohérence.
 */
public final class CacheKeys {

    private CacheKeys() {
        throw new UnsupportedOperationException("Classe utilitaire, ne peut pas être instanciée");
    }

    private static final String SEPARATOR = ":";
    private static final String PREFIX = "erp";

    // ============================================
    // Générateurs de clés génériques
    // ============================================

    /**
     * Crée une clé pour une entité avec son ID.
     * Format: erp:service:entity:id
     */
    public static String entityById(String service, String entityType, UUID id) {
        return String.join(SEPARATOR, PREFIX, service, entityType, id.toString());
    }

    /**
     * Crée une clé pour une entité avec un identifiant string.
     */
    public static String entityById(String service, String entityType, String id) {
        return String.join(SEPARATOR, PREFIX, service, entityType, id);
    }

    /**
     * Crée une clé pour une liste d'entités.
     * Format: erp:service:entity:list
     */
    public static String entityList(String service, String entityType) {
        return String.join(SEPARATOR, PREFIX, service, entityType, "list");
    }

    /**
     * Crée une clé pour une page d'entités.
     * Format: erp:service:entity:page:pageNumber:pageSize
     */
    public static String entityPage(String service, String entityType, int page, int size) {
        return String.join(SEPARATOR, PREFIX, service, entityType, "page", 
            String.valueOf(page), String.valueOf(size));
    }

    /**
     * Crée une clé pour un compteur.
     * Format: erp:service:counter:name
     */
    public static String counter(String service, String counterName) {
        return String.join(SEPARATOR, PREFIX, service, "counter", counterName);
    }

    /**
     * Crée une clé pour un lock distribué.
     * Format: erp:lock:resource:id
     */
    public static String lock(String resource, String id) {
        return String.join(SEPARATOR, PREFIX, "lock", resource, id);
    }

    // ============================================
    // Clés spécifiques - Auth & User
    // ============================================

    public static String userById(UUID userId) {
        return entityById("auth", "user", userId);
    }

    public static String userByEmail(String email) {
        return String.join(SEPARATOR, PREFIX, "auth", "user", "email", email);
    }

    public static String userByUsername(String username) {
        return String.join(SEPARATOR, PREFIX, "auth", "user", "username", username);
    }

    public static String userPermissions(UUID userId) {
        return String.join(SEPARATOR, PREFIX, "auth", "user", userId.toString(), "permissions");
    }

    public static String userRoles(UUID userId) {
        return String.join(SEPARATOR, PREFIX, "auth", "user", userId.toString(), "roles");
    }

    public static String roleById(UUID roleId) {
        return entityById("auth", "role", roleId);
    }

    public static String sessionToken(String token) {
        return String.join(SEPARATOR, PREFIX, "auth", "session", token);
    }

    public static String refreshToken(String token) {
        return String.join(SEPARATOR, PREFIX, "auth", "refresh", token);
    }

    // ============================================
    // Clés spécifiques - Comptabilité
    // ============================================

    public static String accountingTransactionById(UUID transactionId) {
        return entityById("comptabilite", "transaction", transactionId);
    }

    public static String invoiceById(UUID invoiceId) {
        return entityById("comptabilite", "invoice", invoiceId);
    }

    public static String invoicesByCustomer(UUID customerId) {
        return String.join(SEPARATOR, PREFIX, "comptabilite", "invoice", "customer", 
            customerId.toString());
    }

    public static String paymentById(UUID paymentId) {
        return entityById("comptabilite", "payment", paymentId);
    }

    // ============================================
    // Clés spécifiques - Projet
    // ============================================

    public static String projectById(UUID projectId) {
        return entityById("projet", "project", projectId);
    }

    public static String taskById(UUID taskId) {
        return entityById("projet", "task", taskId);
    }

    public static String tasksByProject(UUID projectId) {
        return String.join(SEPARATOR, PREFIX, "projet", "task", "project", 
            projectId.toString());
    }

    public static String projectMembers(UUID projectId) {
        return String.join(SEPARATOR, PREFIX, "projet", "project", projectId.toString(), "members");
    }

    // ============================================
    // Clés spécifiques - RH & Paie
    // ============================================

    public static String employeeById(UUID employeeId) {
        return entityById("rh", "employee", employeeId);
    }

    public static String employeeByEmail(String email) {
        return String.join(SEPARATOR, PREFIX, "rh", "employee", "email", email);
    }

    public static String payrollById(UUID payrollId) {
        return entityById("rh", "payroll", payrollId);
    }

    public static String leaveRequestById(UUID leaveId) {
        return entityById("rh", "leave", leaveId);
    }

    // ============================================
    // Clés spécifiques - Vente
    // ============================================

    public static String orderById(UUID orderId) {
        return entityById("vente", "order", orderId);
    }

    public static String ordersByCustomer(UUID customerId) {
        return String.join(SEPARATOR, PREFIX, "vente", "order", "customer", 
            customerId.toString());
    }

    public static String customerById(UUID customerId) {
        return entityById("vente", "customer", customerId);
    }

    public static String productById(UUID productId) {
        return entityById("vente", "product", productId);
    }

    // ============================================
    // Patterns pour la recherche
    // ============================================

    public static String allUserKeys() {
        return String.join(SEPARATOR, PREFIX, "auth", "user", "*");
    }

    public static String allServiceKeys(String service) {
        return String.join(SEPARATOR, PREFIX, service, "*");
    }

    public static String allEntityKeys(String service, String entityType) {
        return String.join(SEPARATOR, PREFIX, service, entityType, "*");
    }

    // ============================================
    // Utilitaires
    // ============================================

    /**
     * Extrait le service name d'une clé.
     */
    public static String extractService(String key) {
        String[] parts = key.split(SEPARATOR);
        return parts.length > 1 ? parts[1] : null;
    }

    /**
     * Extrait le type d'entité d'une clé.
     */
    public static String extractEntityType(String key) {
        String[] parts = key.split(SEPARATOR);
        return parts.length > 2 ? parts[2] : null;
    }

    /**
     * Extrait l'ID d'une clé.
     */
    public static String extractId(String key) {
        String[] parts = key.split(SEPARATOR);
        return parts.length > 3 ? parts[3] : null;
    }

}
