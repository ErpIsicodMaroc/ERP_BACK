package ma.erp.toolkit.util;

import org.springframework.stereotype.Component;

/**
 * Utilitaires pour formater le code généré.
 * Indentation, nettoyage, beautification.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Component
public class CodeFormatter {

    private static final String INDENT = "    "; // 4 espaces

    /**
     * Compte le nombre de lignes de code (non vides).
     */
    public int countLines(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        
        String[] lines = content.split("\n");
        int count = 0;
        
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                count++;
            }
        }
        
        return count;
    }

    /**
     * Compte toutes les lignes (y compris vides).
     */
    public int countAllLines(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        
        return content.split("\n").length;
    }

    /**
     * Supprime les lignes vides en double.
     */
    public String removeExtraBlankLines(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        return content.replaceAll("(\r?\n){3,}", "\n\n");
    }

    /**
     * Indente tout le contenu d'un certain nombre d'espaces.
     */
    public String indent(String content, int spaces) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        String indentation = " ".repeat(spaces);
        String[] lines = content.split("\n");
        StringBuilder result = new StringBuilder();
        
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                result.append(indentation).append(line).append("\n");
            } else {
                result.append("\n");
            }
        }
        
        return result.toString();
    }

    /**
     * Assure que le fichier se termine par un saut de ligne.
     */
    public String ensureTrailingNewline(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        if (!content.endsWith("\n")) {
            return content + "\n";
        }
        
        return content;
    }

    /**
     * Formate une Javadoc multiligne.
     */
    public String formatJavadoc(String description, int indentLevel) {
        if (description == null || description.isEmpty()) {
            return "";
        }
        
        String indent = INDENT.repeat(indentLevel);
        StringBuilder javadoc = new StringBuilder();
        
        javadoc.append(indent).append("/**\n");
        
        String[] lines = description.split("\n");
        for (String line : lines) {
            javadoc.append(indent).append(" * ").append(line).append("\n");
        }
        
        javadoc.append(indent).append(" */\n");
        
        return javadoc.toString();
    }

    /**
     * Calcule la taille du contenu en octets.
     */
    public long calculateSize(String content) {
        if (content == null) {
            return 0;
        }
        
        return content.getBytes().length;
    }

    /**
     * Calcule le checksum MD5 du contenu.
     */
    public String calculateChecksum(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(content.getBytes());
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Nettoie le code en supprimant les espaces en trop et les imports inutiles.
     */
    public String cleanCode(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        // Supprimer les imports java.lang.* (toujours implicitement importés en Java)
        content = removeJavaLangImports(content);
        
        // Supprimer les espaces en fin de ligne
        content = content.replaceAll("[ \t]+$", "");
        
        // Supprimer les lignes vides multiples
        content = removeExtraBlankLines(content);
        
        // Assurer un saut de ligne final
        content = ensureTrailingNewline(content);
        
        return content;
    }

    /**
     * Supprime les imports java.lang.* inutiles (toujours implicitement disponibles en Java).
     * Ex: import java.lang.String; import java.lang.Integer; etc.
     */
    private String removeJavaLangImports(String content) {
        return content.replaceAll("import java\\.lang\\.[A-Z]\\w*;\\s*\\n", "");
    }

    /**
     * Wrap les lignes longues (commentaires).
     */
    public String wrapComments(String comment, int maxLength) {
        if (comment == null || comment.length() <= maxLength) {
            return comment;
        }
        
        StringBuilder wrapped = new StringBuilder();
        String[] words = comment.split(" ");
        int currentLength = 0;
        
        for (String word : words) {
            if (currentLength + word.length() > maxLength) {
                wrapped.append("\n");
                currentLength = 0;
            }
            
            wrapped.append(word).append(" ");
            currentLength += word.length() + 1;
        }
        
        return wrapped.toString().trim();
    }
}
