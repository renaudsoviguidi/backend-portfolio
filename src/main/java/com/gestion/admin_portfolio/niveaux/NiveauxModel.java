package com.gestion.admin_portfolio.niveaux;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gestion.admin_portfolio.languesniveaux.LanguesNiveauxModel;
import com.gestion.admin_portfolio.rolesusers.RolesUsersModel;
import com.gestion.admin_portfolio.statuts.StatutsModel;
import com.gestion.admin_portfolio.users.UsersModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@Table(name = NiveauxModel.TABLE_NAME)
public class NiveauxModel {
    /// - Nom de table
    public static final String TABLE_NAME = "niveaux";

    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Id niveau", example = "1")
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    private String ref;

    @ManyToOne
    @JoinColumn(name = "statut_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ColumnDefault("1")
    @Schema(description = "Statut")
    private StatutsModel statuts;

    @Transient
    Long statutId;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Schema(description = "Créé par")
    private UsersModel createdBy;

    @ManyToOne
    @JoinColumn(name = "updated_by", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Schema(description = "Modifié par")
    private UsersModel updatedBy;

    @Column(name="libelle", nullable = false, unique = true, length = 100)
    private String libelleNiveau;

    @Column(name = "is_niveau_europeen", nullable = false)
    @ColumnDefault("0")
    private Boolean isNiveauEuropeenNiveau;

    @Column(name="description", nullable = true)
    private String descriptionNiveau;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    @Schema(description = "Date d'enregistrement")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Africa/Porto-Novo")
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
    @Schema(description = "Date de modification")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Africa/Porto-Novo")
    private Date updatedAt;

    @OneToMany(mappedBy = "niveaux", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<LanguesNiveauxModel> languesNiveaux = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        Date currentDate = new Date();
        createdAt = currentDate;
        updatedAt = currentDate;

        /// - Ajout du champ ref à chaque enregistrement
        if (ref == null) {
            ref = UUID.randomUUID().toString();
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }

    public NiveauxModel() {

    }

    public NiveauxModel(StatutsModel statuts, String libelleNiveau, Boolean isNiveauEuropeenNiveau, String descriptionNiveau, UsersModel createdBy, UsersModel updatedBy) {
        this.statuts = statuts;
        this.libelleNiveau = libelleNiveau;
        this.isNiveauEuropeenNiveau = isNiveauEuropeenNiveau;
        this.descriptionNiveau = descriptionNiveau;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "ReseauModel{" +
                "id=" + id +
                "ref=" + ref +
                ", statuts=" + statuts +
                ", libelleNiveau='" + libelleNiveau + '\'' +
                ", isNiveauEuropeenNiveau='" + isNiveauEuropeenNiveau + '\'' +
                ", descriptionNiveau='" + descriptionNiveau + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", createdBy=" + createdBy +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
