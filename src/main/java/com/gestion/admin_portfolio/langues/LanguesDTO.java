package com.gestion.admin_portfolio.langues;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Set;

@Data
public class LanguesDTO {

    private Long id;

    private String ref;

    @NotEmpty(message = "Le champ libellé est obligatoire.")
    private String libelleLangue;

    private String descriptionLangue;

    private String certificationLangueNiveau;

    private String mentionLangueNiveau;

    private Long statutId;

    private Long niveauId;

    private Long createdBy;

    private Long updatedBy;
}
