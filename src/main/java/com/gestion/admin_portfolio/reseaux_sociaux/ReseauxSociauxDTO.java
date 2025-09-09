package com.gestion.admin_portfolio.reseaux_sociaux;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReseauxSociauxDTO {

    private Long id;

    private String ref;

    @NotEmpty(message = "Le champ libelle est obligatoire.")
    @Size(message = "Maximum 100 caractères", min = 3, max = 100)
    private String libelleReseau;

    @NotEmpty(message = "Le champ url est obligatoire.")
    private String urlReseau;

    private String descriptionReseau;

    private Long statutId;

    private Long createdBy;

    private Long updatedBy;
}
