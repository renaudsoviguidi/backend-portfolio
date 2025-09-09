package com.gestion.admin_portfolio.competences;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gestion.admin_portfolio.enums.EnumLevel;
import com.gestion.admin_portfolio.statuts.StatutsModel;
import com.gestion.admin_portfolio.users.UsersModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
import java.util.UUID;

@Data
@Entity
@Table(name = CompetencesModel.TABLE_NAME)
public class CompetencesModel {
    /// - Nom de table
    public static final String TABLE_NAME = "competences";

    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Id competence", example = "1")
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    @Schema(description = "Référence sécurisée competence", example = "50b507fd-d472-48f6-8808-d0839fe10de4")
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
    @Schema(description = "Libellé compétence")
    private String libelleCompetence;

    @Enumerated(EnumType.STRING)
    @Column(name="niveau", nullable = false, length = 255)
    private EnumLevel niveauCompetence;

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

    public CompetencesModel() {

    }

    public CompetencesModel(StatutsModel statuts, String libelleCompetence, EnumLevel niveauCompetence, UsersModel createdBy, UsersModel updatedBy) {
        this.statuts = statuts;
        this.libelleCompetence = libelleCompetence;
        this.niveauCompetence = niveauCompetence;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "ReseauModel{" +
                "id=" + id +
                "ref=" + ref +
                ", statuts=" + statuts +
                ", libelleCompetence='" + libelleCompetence + '\'' +
                ", niveauCompetence='" + niveauCompetence + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", createdBy=" + createdBy +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
