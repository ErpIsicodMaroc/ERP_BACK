package ma.erp.toolkit.service;

import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.response.ValidationResponse;
import ma.erp.toolkit.model.ValidationIssue;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service de validation du code généré.
 * Vérifie la syntaxe, les conventions et les bonnes pratiques.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class CodeValidatorService {

    /**
     * Valide du code Java.
     *
     * @param code     le code source à valider
     * @param language le langage (java, sql, yaml)
     * @return ValidationResponse avec les problèmes détectés
     */
    public ValidationResponse validate(String code, String language) {
        log.debug("Validating {} code ({} chars)", language, code != null ? code.length() : 0);

        List<ValidationIssue> issues = new ArrayList<>();

        if (code == null || code.isBlank()) {
            issues.add(ValidationIssue.builder()
                    .severity("ERROR")
                    .code("EMPTY_CODE")
                    .message("Le code source est vide")
                    .build());
            return buildResponse(issues);
        }

        switch (language.toLowerCase()) {
            case "java" -> validateJavaCode(code, issues);
            case "sql" -> validateSqlCode(code, issues);
            case "yaml", "yml" -> validateYamlCode(code, issues);
            default -> issues.add(ValidationIssue.builder()
                    .severity("WARNING")
                    .code("UNKNOWN_LANGUAGE")
                    .message("Langage non supporté pour la validation: " + language)
                    .build());
        }

        return buildResponse(issues);
    }

    /**
     * Valide du code Java pour les conventions ERP.
     */
    private void validateJavaCode(String code, List<ValidationIssue> issues) {
        String[] lines = code.split("\n");

        // Vérifier la déclaration de package
        if (!code.contains("package ")) {
            issues.add(ValidationIssue.builder()
                    .severity("ERROR")
                    .code("MISSING_PACKAGE")
                    .message("Déclaration de package manquante")
                    .lineNumber(1)
                    .suggestion("Ajoutez une déclaration 'package' en début de fichier")
                    .build());
        }

        // Vérifier System.out.println
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].contains("System.out.println") || lines[i].contains("System.err.println")) {
                issues.add(ValidationIssue.builder()
                        .severity("WARNING")
                        .code("SYSOUT_USAGE")
                        .message("Utilisez SLF4J (@Slf4j) au lieu de System.out.println")
                        .lineNumber(i + 1)
                        .suggestion("Remplacez par log.info(), log.debug(), etc.")
                        .build());
            }
        }

        // Vérifier les annotations de classe
        if (code.contains("public class") && !code.contains("@")) {
            issues.add(ValidationIssue.builder()
                    .severity("INFO")
                    .code("NO_ANNOTATIONS")
                    .message("Aucune annotation trouvée sur la classe")
                    .suggestion("Ajoutez des annotations Lombok (@Data, @Slf4j) ou Spring (@Service, @RestController)")
                    .build());
        }

        // Vérifier les champs non privés
        Pattern fieldPattern = Pattern.compile("^\\s+(public|protected)\\s+\\w+\\s+\\w+\\s*;", Pattern.MULTILINE);
        Matcher matcher = fieldPattern.matcher(code);
        while (matcher.find()) {
            issues.add(ValidationIssue.builder()
                    .severity("WARNING")
                    .code("NON_PRIVATE_FIELD")
                    .message("Les champs doivent être privés (encapsulation)")
                    .suggestion("Utilisez 'private' et ajoutez @Getter/@Setter de Lombok")
                    .build());
        }

        // Vérifier les raw types
        if (code.contains("List ") || code.contains("Map ") || code.contains("Set ")) {
            issues.add(ValidationIssue.builder()
                    .severity("WARNING")
                    .code("RAW_TYPE")
                    .message("Utilisez des types génériques (List<String> au lieu de List)")
                    .suggestion("Spécifiez le type paramétré")
                    .build());
        }

        // Vérifier Javadoc sur les classes publiques
        if (code.contains("public class") && !code.contains("/**")) {
            issues.add(ValidationIssue.builder()
                    .severity("INFO")
                    .code("MISSING_JAVADOC")
                    .message("Javadoc manquante sur la classe publique")
                    .suggestion("Ajoutez une Javadoc décrivant la classe")
                    .build());
        }
    }

    /**
     * Valide du code SQL.
     */
    private void validateSqlCode(String code, List<ValidationIssue> issues) {
        if (!code.toUpperCase().contains("CREATE TABLE") && !code.toUpperCase().contains("ALTER TABLE")
                && !code.toUpperCase().contains("INSERT") && !code.toUpperCase().contains("<DATABASECHANGELOG")) {
            issues.add(ValidationIssue.builder()
                    .severity("WARNING")
                    .code("NO_DDL")
                    .message("Aucune instruction DDL/DML détectée")
                    .build());
        }
    }

    /**
     * Valide du code YAML.
     */
    private void validateYamlCode(String code, List<ValidationIssue> issues) {
        if (code.contains("\t")) {
            issues.add(ValidationIssue.builder()
                    .severity("ERROR")
                    .code("TABS_IN_YAML")
                    .message("Les tabulations ne sont pas autorisées en YAML")
                    .suggestion("Remplacez les tabulations par des espaces (2 ou 4)")
                    .build());
        }
    }

    /**
     * Construit la réponse de validation.
     */
    private ValidationResponse buildResponse(List<ValidationIssue> issues) {
        long errorCount = issues.stream().filter(i -> "ERROR".equals(i.getSeverity())).count();
        long warningCount = issues.stream().filter(i -> "WARNING".equals(i.getSeverity())).count();
        long infoCount = issues.stream().filter(i -> "INFO".equals(i.getSeverity())).count();

        List<String> recommendations = new ArrayList<>();
        if (errorCount > 0) recommendations.add("Corrigez les " + errorCount + " erreur(s) avant de continuer");
        if (warningCount > 0) recommendations.add("Revoyez les " + warningCount + " avertissement(s)");
        if (issues.isEmpty()) recommendations.add("Le code est conforme aux standards ERP ISICOD");

        return ValidationResponse.builder()
                .valid(errorCount == 0)
                .issueCount(issues.size())
                .issues(issues)
                .summary(String.format("%d erreur(s), %d avertissement(s), %d info(s)", errorCount, warningCount, infoCount))
                .recommendations(recommendations)
                .build();
    }
}
