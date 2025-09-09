package com.gestion.admin_portfolio.statuts;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gestion.admin_portfolio.users.UsersModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
import java.util.UUID;

@Data
@Entity
@Table(name = StatutsModel.TABLE_NAME)
public class StatutsModel {
    /// Nom de la table
    public static final String TABLE_NAME = "statuts";

    /// Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Statut Id", example = "1")
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    @Schema(description = "Référence sécurisée du statut", example = "50b507fd-d472-48f6-8808-d0839fe10de4")
    private String ref;

    @Column(name="libelle", nullable = false, unique = true, length = 100)
    @Schema(description = "Libelle du statut")
    private String libelleStatut;

    @Column(name="description", nullable = true)
    @Schema(description = "Description du statut")
    private String descriptionStatut;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    @Schema(description = "Date enregistrement")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Africa/Porto-Novo")
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
    @Schema(description = "Date modification")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Africa/Porto-Novo")
    private Date updatedAt;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Schema(description = "Créé par")
    private UsersModel createdBy;

    @ManyToOne
    @JoinColumn(name = "updated_by", nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Schema(description = "Modifié par")
    private UsersModel updatedBy;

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

    public StatutsModel() {

    }

    public StatutsModel(String libelleStatut, String descriptionStatut, UsersModel createdBy, UsersModel updatedBy) {
        this.libelleStatut = libelleStatut;
        this.descriptionStatut = descriptionStatut;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "StatutsModel{" +
                "id=" + id +
                "ref=" + ref +
                ", libelleStatut=" + libelleStatut +
                ", descriptionStatut='" + descriptionStatut + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", createdBy=" + createdBy +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
