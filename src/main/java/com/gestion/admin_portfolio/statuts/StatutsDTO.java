package com.gestion.admin_portfolio.statuts;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StatutsDTO {
    private Long id;

    private String ref;

    @NotEmpty(message = "Le champ libelle est obligatoire.")
    @Size(message = "Maximum 100 caractères", min = 3, max = 100)
    private String libelleStatut;

    private String descriptionStatut;
}
