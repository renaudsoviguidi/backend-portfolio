package com.gestion.admin_portfolio.reseaux_sociaux;

import com.fasterxml.jackson.annotation.JsonFormat;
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
@Table(name = ReseauxSociauxModel.TABLE_NAME)
public class ReseauxSociauxModel {

    /// - Nom de table
    public static final String TABLE_NAME = "reseaux_sociaux";

    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Id etat civil", example = "1")
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    @Schema(description = "Référence sécurisée état civil", example = "50b507fd-d472-48f6-8808-d0839fe10de4")
    private String ref;

    @ManyToOne
    @JoinColumn(name = "statut_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ColumnDefault("1")
    @Schema(description = "Statut du état civil")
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
    @Schema(description = "Libellé état civil")
    private String libelleReseau;

    @Column(name="url", nullable = false, length = 255)
    @Schema(description = "Url du réseau social")
    private String urlReseau;

    @Column(name="description", nullable = true)
    @Schema(description = "Description état civil")
    private String descriptionReseau;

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

    public ReseauxSociauxModel() {

    }

    public ReseauxSociauxModel(StatutsModel statuts, String libelleReseau, String descriptionReseau, UsersModel createdBy, UsersModel updatedBy) {
        this.statuts = statuts;
        this.libelleReseau = libelleReseau;
        this.descriptionReseau = descriptionReseau;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "ReseauxSociauxModel{" +
                "id=" + id +
                "ref=" + ref +
                ", statuts=" + statuts +
                ", libelleReseau='" + libelleReseau + '\'' +
                ", urlReseau='" + urlReseau + '\'' +
                ", descriptionReseau='" + descriptionReseau + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", createdBy=" + createdBy +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
