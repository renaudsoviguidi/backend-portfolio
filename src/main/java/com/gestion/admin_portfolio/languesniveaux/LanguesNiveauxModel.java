package com.gestion.admin_portfolio.languesniveaux;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.admin_portfolio.langues.LanguesModel;
import com.gestion.admin_portfolio.niveaux.NiveauxModel;
import com.gestion.admin_portfolio.roles.RolesModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
import java.util.UUID;

@Entity
@Data
@Table(name = LanguesNiveauxModel.TABLE_NAME)
public class LanguesNiveauxModel {

    /// - Nom de table
    public static final String TABLE_NAME = "langues_niveaux";

    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Id langue niveau", example = "1")
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    private String ref;

    @Column(name="certification", nullable = true, length = 255)
    private String certificationLangueNiveau;

    @Column(name="mention", nullable = true, length = 255)
    private String mentionLangueNiveau;

    @ManyToOne
    @JoinColumn(name = "langue_id")
    @JsonBackReference
    @OnDelete(action = OnDeleteAction.CASCADE)
    private LanguesModel langues;

    @Transient
    private Long langueId;

    @ManyToOne
    @JoinColumn(name = "niveau_id")
    @JsonManagedReference
    @OnDelete(action = OnDeleteAction.CASCADE)
    private NiveauxModel niveaux;

    @Transient
    private Long niveauId;

    @PrePersist
    public void prePersist() {

        /// - Ajout du champ ref à chaque enregistrement
        if (ref == null) {
            ref = UUID.randomUUID().toString();
        }
    }

    public LanguesNiveauxModel() {

    }
}
