package com.gestion.admin_portfolio.niveaux;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class NiveauxDTO {

    private Long id;

    private String ref;

    @NotEmpty(message = "Le champ libelle est obligatoire.")
    private String libelleNiveau;

    private Boolean isNiveauEuropeenNiveau;

    private String descriptionNiveau;

    private Long statutId;

    private Long createdBy;

    private Long updatedBy;
}
