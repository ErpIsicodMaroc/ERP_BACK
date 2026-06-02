package ma.erp.toolkit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Représente un fichier généré.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneratedFile {

    private String fileName; // Ex: Facture.java

    private String filePath; // Ex: src/main/java/ma/erp/compta/entity/Facture.java

    private String content; // Contenu complet du fichier

    private String fileType; // ENTITY, DTO, REPOSITORY, SERVICE, CONTROLLER, MAPPER, TEST, SQL, CONFIG

    private String language; // java, sql, yaml, xml

    private Integer linesOfCode;

    private String packageName; // Package Java du fichier

    private String className; // Nom de la classe (si applicable)

    private Long sizeInBytes;

    private String checksum; // MD5 ou SHA256 du contenu
}
