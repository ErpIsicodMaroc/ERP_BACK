package ma.erp.toolkit.util;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utilitaires pour les conventions de nommage.
 * Conversions entre CamelCase, snake_case, kebab-case, etc.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Component
public class NamingUtils {

    /**
     * Convertit CamelCase en snake_case.
     * Ex: "MonEntite" → "mon_entite"
     */
    public String camelToSnakeCase(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }
        
        String regex = "([a-z])([A-Z]+)";
        String replacement = "$1_$2";
        
        return camelCase
                .replaceAll(regex, replacement)
                .toLowerCase();
    }

    /**
     * Convertit CamelCase en kebab-case.
     * Ex: "MonEntite" → "mon-entite"
     */
    public String camelToKebabCase(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }
        
        String regex = "([a-z])([A-Z]+)";
        String replacement = "$1-$2";
        
        return camelCase
                .replaceAll(regex, replacement)
                .toLowerCase();
    }

    /**
     * Convertit snake_case en CamelCase.
     * Ex: "mon_entite" → "MonEntite"
     */
    public String snakeToCamelCase(String snakeCase) {
        if (snakeCase == null || snakeCase.isEmpty()) {
            return snakeCase;
        }
        
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = true;
        
        for (char ch : snakeCase.toCharArray()) {
            if (ch == '_') {
                capitalizeNext = true;
            } else {
                if (capitalizeNext) {
                    result.append(Character.toUpperCase(ch));
                    capitalizeNext = false;
                } else {
                    result.append(ch);
                }
            }
        }
        
        return result.toString();
    }

    /**
     * Convertit kebab-case en CamelCase.
     * Ex: "mon-entite" → "MonEntite"
     */
    public String kebabToCamelCase(String kebabCase) {
        if (kebabCase == null || kebabCase.isEmpty()) {
            return kebabCase;
        }
        
        return snakeToCamelCase(kebabCase.replace('-', '_'));
    }

    /**
     * Convertit en PascalCase (première lettre majuscule).
     * Ex: "monEntite" → "MonEntite"
     */
    public String toPascalCase(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * Convertit en camelCase (première lettre minuscule).
     * Ex: "MonEntite" → "monEntite"
     */
    public String toCamelCase(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        
        return Character.toLowerCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * Pluralise un nom en anglais (heuristique simple).
     * Ex: "Entity" → "Entities", "User" → "Users"
     */
    public String pluralize(String singular) {
        if (singular == null || singular.isEmpty()) {
            return singular;
        }
        
        if (singular.endsWith("y") && !singular.endsWith("ay") && !singular.endsWith("ey") 
                && !singular.endsWith("oy") && !singular.endsWith("uy")) {
            return singular.substring(0, singular.length() - 1) + "ies";
        }
        
        if (singular.endsWith("s") || singular.endsWith("x") || singular.endsWith("z") 
                || singular.endsWith("ch") || singular.endsWith("sh")) {
            return singular + "es";
        }
        
        return singular + "s";
    }

    /**
     * Extrait le nom du package depuis un serviceName.
     * Ex: "comptabilite-service" → "ma.erp.comptabilite"
     */
    public String extractPackageName(String serviceName, String packagePrefix) {
        if (serviceName == null || serviceName.isEmpty()) {
            return packagePrefix;
        }
        
        String sanitized = serviceName
                .toLowerCase()
                .replace("-service", "")
                .replace("_", "")
                .replace("-", "");
        
        return packagePrefix + "." + sanitized;
    }

    /**
     * Génère un nom de table depuis un nom d'entité.
     * Ex: "Facture" → "factures"
     */
    public String toTableName(String entityName) {
        if (entityName == null || entityName.isEmpty()) {
            return entityName;
        }
        
        String snakeCase = camelToSnakeCase(entityName);
        return pluralize(snakeCase);
    }

    /**
     * Génère un nom de variable depuis un nom de classe.
     * Ex: "FactureService" → "factureService"
     */
    public String toVariableName(String className) {
        return toCamelCase(className);
    }

    /**
     * Vérifie si un nom respecte la convention Java (identifiant valide).
     */
    public boolean isValidJavaIdentifier(String identifier) {
        if (identifier == null || identifier.isEmpty()) {
            return false;
        }
        
        if (!Character.isJavaIdentifierStart(identifier.charAt(0))) {
            return false;
        }
        
        for (int i = 1; i < identifier.length(); i++) {
            if (!Character.isJavaIdentifierPart(identifier.charAt(i))) {
                return false;
            }
        }
        
        return true;
    }
}
