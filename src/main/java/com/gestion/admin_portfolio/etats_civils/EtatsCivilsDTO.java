package com.gestion.admin_portfolio.etats_civils;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EtatsCivilsDTO {

    private Long id;

    private String ref;

    @NotEmpty(message = "Le champ libelle est obligatoire.")
    @Size(message = "Maximum 100 caractères", min = 3, max = 100)
    private String libelleEtatCivil;

    private String descriptionEtatCivil;

    private Long statutId;

    private Long createdBy;

    private Long updatedBy;
}
