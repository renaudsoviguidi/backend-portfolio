package com.gestion.admin_portfolio.competences;

import com.gestion.admin_portfolio.enums.EnumLevel;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompetencesDTO {
    private Long id;

    private String ref;

    @NotEmpty(message = "Le champ libelle est obligatoire.")
    @Size(message = "Maximum 100 caractères", min = 3, max = 100)
    private String libelleCompetence;

    @NotNull(message = "Le champ niveau est obligatoire.")
    private EnumLevel niveauCompetence;

    private Long statutId;

    private Long createdBy;

    private Long updatedBy;
}
