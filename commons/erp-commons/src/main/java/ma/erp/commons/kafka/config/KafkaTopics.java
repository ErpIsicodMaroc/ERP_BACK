package ma.erp.commons.kafka.config;

/**
 * Constantes pour les topics Kafka.
 * Centralise tous les noms de topics pour éviter les erreurs de typo.
 */
public final class KafkaTopics {

    private KafkaTopics() {
        throw new UnsupportedOperationException("Classe utilitaire, ne peut pas être instanciée");
    }

    // ============================================
    // Topics Auth & User
    // ============================================
    public static final String USER_EVENTS = "erp.auth.user.events";
    public static final String USER_CREATED = "erp.auth.user.created";
    public static final String USER_UPDATED = "erp.auth.user.updated";
    public static final String USER_DELETED = "erp.auth.user.deleted";
    public static final String ROLE_EVENTS = "erp.auth.role.events";

    // ============================================
    // Topics Comptabilité
    // ============================================
    public static final String ACCOUNTING_EVENTS = "erp.comptabilite.events";
    public static final String TRANSACTION_CREATED = "erp.comptabilite.transaction.created";
    public static final String INVOICE_CREATED = "erp.comptabilite.invoice.created";
    public static final String INVOICE_PAID = "erp.comptabilite.invoice.paid";
    public static final String PAYMENT_RECEIVED = "erp.comptabilite.payment.received";

    // ============================================
    // Topics Projet
    // ============================================
    public static final String PROJECT_EVENTS = "erp.projet.events";
    public static final String PROJECT_CREATED = "erp.projet.created";
    public static final String PROJECT_UPDATED = "erp.projet.updated";
    public static final String TASK_CREATED = "erp.projet.task.created";
    public static final String TASK_COMPLETED = "erp.projet.task.completed";

    // ============================================
    // Topics RH & Paie
    // ============================================
    public static final String HR_EVENTS = "erp.rh.events";
    public static final String EMPLOYEE_CREATED = "erp.rh.employee.created";
    public static final String EMPLOYEE_UPDATED = "erp.rh.employee.updated";
    public static final String PAYROLL_GENERATED = "erp.rh.payroll.generated";
    public static final String LEAVE_REQUEST = "erp.rh.leave.request";
    public static final String LEAVE_APPROVED = "erp.rh.leave.approved";

    // ============================================
    // Topics Vente
    // ============================================
    public static final String SALES_EVENTS = "erp.vente.events";
    public static final String ORDER_CREATED = "erp.vente.order.created";
    public static final String ORDER_CONFIRMED = "erp.vente.order.confirmed";
    public static final String ORDER_SHIPPED = "erp.vente.order.shipped";
    public static final String ORDER_DELIVERED = "erp.vente.order.delivered";
    public static final String CUSTOMER_CREATED = "erp.vente.customer.created";

    // ============================================
    // Topics Notifications
    // ============================================
    public static final String NOTIFICATION_EMAIL = "erp.notification.email";
    public static final String NOTIFICATION_SMS = "erp.notification.sms";
    public static final String NOTIFICATION_PUSH = "erp.notification.push";

    // ============================================
    // Topics Audit
    // ============================================
    public static final String AUDIT_LOG = "erp.audit.log";
    public static final String SECURITY_EVENTS = "erp.security.events";

    // ============================================
    // Dead Letter Queue
    // ============================================
    public static final String DLQ_EVENTS = "erp.dlq.events";
}
