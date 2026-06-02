package ma.erp.toolkit.util;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Convertisseur de types entre formats texte et JavaPoet.
 * Gère la conversion vers les types Java et SQL.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Component
public class TypeConverter {

    private static final Map<String, Class<?>> JAVA_TYPE_MAP = new HashMap<>();
    private static final Map<String, String> SQL_TYPE_MAP = new HashMap<>();

    static {
        // Types Java
        JAVA_TYPE_MAP.put("String", String.class);
        JAVA_TYPE_MAP.put("Integer", Integer.class);
        JAVA_TYPE_MAP.put("int", int.class);
        JAVA_TYPE_MAP.put("Long", Long.class);
        JAVA_TYPE_MAP.put("long", long.class);
        JAVA_TYPE_MAP.put("Double", Double.class);
        JAVA_TYPE_MAP.put("double", double.class);
        JAVA_TYPE_MAP.put("Boolean", Boolean.class);
        JAVA_TYPE_MAP.put("boolean", boolean.class);
        JAVA_TYPE_MAP.put("BigDecimal", BigDecimal.class);
        JAVA_TYPE_MAP.put("LocalDate", LocalDate.class);
        JAVA_TYPE_MAP.put("LocalDateTime", LocalDateTime.class);
        JAVA_TYPE_MAP.put("UUID", UUID.class);

        // Types SQL (PostgreSQL)
        SQL_TYPE_MAP.put("String", "VARCHAR(255)");
        SQL_TYPE_MAP.put("Integer", "INTEGER");
        SQL_TYPE_MAP.put("int", "INTEGER");
        SQL_TYPE_MAP.put("Long", "BIGINT");
        SQL_TYPE_MAP.put("long", "BIGINT");
        SQL_TYPE_MAP.put("Double", "DOUBLE PRECISION");
        SQL_TYPE_MAP.put("double", "DOUBLE PRECISION");
        SQL_TYPE_MAP.put("Boolean", "BOOLEAN");
        SQL_TYPE_MAP.put("boolean", "BOOLEAN");
        SQL_TYPE_MAP.put("BigDecimal", "NUMERIC(19,2)");
        SQL_TYPE_MAP.put("LocalDate", "DATE");
        SQL_TYPE_MAP.put("LocalDateTime", "TIMESTAMP");
        SQL_TYPE_MAP.put("UUID", "UUID");
    }

    /**
     * Convertit un type texte en TypeName JavaPoet.
     * Ex: "String" → TypeName pour String
     * Note: Pour les types java.lang (String, Integer, Boolean...),
     * on utilise ClassName.get("java.lang", "X") au lieu de ClassName.get(X.class)
     * afin que JavaPoet ne génère pas d'import java.lang.* inutile.
     */
    public TypeName toJavaType(String typeString) {
        if (typeString == null || typeString.isEmpty()) {
            return ClassName.get(Object.class);
        }

        // Vérifier si c'est un type générique (ex: List<String>)
        if (typeString.contains("<")) {
            return handleGenericType(typeString);
        }

        Class<?> javaClass = JAVA_TYPE_MAP.get(typeString);
        if (javaClass != null) {
            // Pour les types java.lang, utiliser ClassName.get(package, simpleName)
            // plutôt que ClassName.get(Class) pour éviter les imports java.lang.*
            if (javaClass.getPackageName().equals("java.lang")) {
                return ClassName.get("java.lang", javaClass.getSimpleName());
            }
            return ClassName.get(javaClass);
        }

        // Type personnalisé : supposer que c'est dans le même package
        return ClassName.bestGuess(typeString);
    }

    /**
     * Convertit un type texte en ClassName JavaPoet.
     */
    public ClassName toJavaTyp(String typeString) {
        TypeName typeName = toJavaType(typeString);
        if (typeName instanceof ClassName) {
            return (ClassName) typeName;
        }
        
        // Fallback
        return ClassName.get(Object.class);
    }

    /**
     * Convertit un type Java en type SQL correspondant.
     * Ex: "String" → "VARCHAR(255)"
     */
    public String toSqlType(String javaType) {
        return toSqlType(javaType, null);
    }

    /**
     * Convertit un type Java en type SQL avec taille optionnelle.
     * Ex: "String", 100 → "VARCHAR(100)"
     */
    public String toSqlType(String javaType, Integer maxLength) {
        String sqlType = SQL_TYPE_MAP.getOrDefault(javaType, "TEXT");

        // Personnaliser VARCHAR avec la longueur
        if ("String".equals(javaType) && maxLength != null) {
            sqlType = "VARCHAR(" + maxLength + ")";
        }

        return sqlType;
    }

    /**
     * Gère les types génériques (List<String>, Map<K,V>, etc.).
     */
    private TypeName handleGenericType(String typeString) {
        // Simplification : supporter List<T> et Map<K,V>
        if (typeString.startsWith("List<")) {
            String innerType = typeString.substring(5, typeString.length() - 1);
            TypeName elementType = toJavaType(innerType);
            return ParameterizedTypeName.get(ClassName.get(java.util.List.class), elementType);
        }

        if (typeString.startsWith("Set<")) {
            String innerType = typeString.substring(4, typeString.length() - 1);
            TypeName elementType = toJavaType(innerType);
            return ParameterizedTypeName.get(ClassName.get(java.util.Set.class), elementType);
        }

        if (typeString.startsWith("Map<")) {
            // Simplification : Map<String, Object>
            return ParameterizedTypeName.get(
                    ClassName.get(java.util.Map.class),
                    ClassName.get(String.class),
                    ClassName.get(Object.class)
            );
        }

        // Fallback
        return ClassName.get(Object.class);
    }

    /**
     * Vérifie si un type est un type primitif Java.
     */
    public boolean isPrimitive(String typeString) {
        return typeString != null && (
                typeString.equals("int") ||
                typeString.equals("long") ||
                typeString.equals("double") ||
                typeString.equals("boolean") ||
                typeString.equals("float") ||
                typeString.equals("byte") ||
                typeString.equals("short") ||
                typeString.equals("char")
        );
    }

    /**
     * Vérifie si un type nécessite une annotation @Column spécifique.
     */
    public boolean requiresColumnDefinition(String typeString) {
        return "BigDecimal".equals(typeString) || "UUID".equals(typeString);
    }

    /**
     * Obtient la valeur par défaut pour un type donné.
     */
    public String getDefaultValue(String typeString) {
        if (typeString == null) {
            return "null";
        }

        switch (typeString) {
            case "int":
            case "Integer":
            case "Long":
            case "long":
                return "0";
            case "double":
            case "Double":
                return "0.0";
            case "boolean":
            case "Boolean":
                return "false";
            case "String":
                return "\"\"";
            default:
                return "null";
        }
    }

    /**
     * Convertit un type SQL en type Java.
     * Ex: "VARCHAR" → "String"
     */
    public String sqlToJavaType(String sqlType) {
        if (sqlType == null || sqlType.isEmpty()) {
            return "String";
        }

        String upperSql = sqlType.toUpperCase();

        if (upperSql.contains("VARCHAR") || upperSql.contains("TEXT") || upperSql.contains("CHAR")) {
            return "String";
        }
        if (upperSql.contains("INT") && !upperSql.contains("BIGINT")) {
            return "Integer";
        }
        if (upperSql.contains("BIGINT")) {
            return "Long";
        }
        if (upperSql.contains("DECIMAL") || upperSql.contains("NUMERIC")) {
            return "BigDecimal";
        }
        if (upperSql.contains("BOOL")) {
            return "Boolean";
        }
        if (upperSql.contains("DATE") && !upperSql.contains("TIMESTAMP")) {
            return "LocalDate";
        }
        if (upperSql.contains("TIMESTAMP")) {
            return "LocalDateTime";
        }
        if (upperSql.contains("UUID")) {
            return "UUID";
        }
        if (upperSql.contains("DOUBLE") || upperSql.contains("FLOAT")) {
            return "Double";
        }

        return "String"; // Fallback
    }
}
