package com.gestion.admin_portfolio.roles;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RolesDTO {
    private Long id;

    private String ref;

    @NotEmpty(message = "Le champ libelle est obligatoire.")
    @Size(message = "Maximum 100 caractères", min = 3, max = 100)
    private String libelleRole;

    private String descriptionRole;

    private Long statutId;
}
