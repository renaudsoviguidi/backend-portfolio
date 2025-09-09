package com.gestion.admin_portfolio.emails;

import org.springframework.util.ResourceUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class EmailTemplateService {
    // Méthode pour charger le fichier HTML et remplacer les variables
    public String loadEmailTemplate(String templateName, Map<String, String> variables) throws IOException {
        // Lire le fichier depuis le répertoire des templates
        String filePath = ResourceUtils.getFile("classpath:templates/emails/" + templateName + ".html").getAbsolutePath();
        String content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);

        // Remplacer les variables dans le contenu
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            content = content.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return content;
    }
}
