package ma.erp.commons.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Classe utilitaire pour les opérations courantes.
 */
@Slf4j
public final class CommonUtils {

    private CommonUtils() {
        throw new UnsupportedOperationException("Classe utilitaire, ne peut pas être instanciée");
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * Vérifie si une chaîne est null ou vide.
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Vérifie si une chaîne n'est pas null ou vide.
     */
    public static boolean isNotNullOrEmpty(String str) {
        return !isNullOrEmpty(str);
    }

    /**
     * Retourne la valeur par défaut si la chaîne est null ou vide.
     */
    public static String defaultIfEmpty(String str, String defaultValue) {
        return isNullOrEmpty(str) ? defaultValue : str;
    }

    /**
     * Génère un UUID unique.
     */
    public static UUID generateUUID() {
        return UUID.randomUUID();
    }

    /**
     * Parse un UUID depuis une chaîne.
     */
    public static UUID parseUUID(String uuidStr) {
        try {
            return UUID.fromString(uuidStr);
        } catch (IllegalArgumentException ex) {
            log.error("UUID invalide: {}", uuidStr);
            return null;
        }
    }

    /**
     * Formate une date au format ISO (yyyy-MM-dd).
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    /**
     * Formate une date-heure au format ISO.
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    /**
     * Parse une date depuis une chaîne ISO.
     */
    public static LocalDate parseDate(String dateStr) {
        if (isNullOrEmpty(dateStr)) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception ex) {
            log.error("Date invalide: {}", dateStr);
            return null;
        }
    }

    /**
     * Parse une date-heure depuis une chaîne ISO.
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (isNullOrEmpty(dateTimeStr)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception ex) {
            log.error("Date-heure invalide: {}", dateTimeStr);
            return null;
        }
    }

    /**
     * Convertit un objet en JSON.
     */
    public static String toJson(Object obj) {
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException ex) {
            log.error("Erreur lors de la conversion en JSON: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * Parse un JSON vers un objet.
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException ex) {
            log.error("Erreur lors du parsing JSON: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * Masque une partie d'une chaîne (utile pour les données sensibles).
     */
    public static String maskString(String input, int visibleChars) {
        if (isNullOrEmpty(input)) {
            return input;
        }
        
        if (input.length() <= visibleChars) {
            return "*".repeat(input.length());
        }
        
        return input.substring(0, visibleChars) + "*".repeat(input.length() - visibleChars);
    }

    /**
     * Capitalise la première lettre d'une chaîne.
     */
    public static String capitalize(String str) {
        if (isNullOrEmpty(str)) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    /**
     * Tronque une chaîne à une longueur maximale.
     */
    public static String truncate(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }
}
