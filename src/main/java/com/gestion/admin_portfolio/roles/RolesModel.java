package com.gestion.admin_portfolio.roles;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = RolesModel.TABLE_NAME)
public class RolesModel {
    /// - Nom de table
    public static final String TABLE_NAME = "roles";

    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Id du role", example = "1")
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    @Schema(description = "Référence sécurisée du rôle", example = "50b507fd-d472-48f6-8808-d0839fe10de4")
    private String ref;

    @ManyToOne
    @JoinColumn(name = "statut_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ColumnDefault("1")
    @Schema(description = "Statut du rôle")
    private StatutsModel statuts;

    @Transient
    Long statutId;

    @Column(name="libelle", nullable = false, unique = true, length = 100)
    @Schema(description = "Libellé du rôle")
    private String libelleRole;

    @Column(name="description", nullable = true)
    @Schema(description = "Description du rôle")
    private String descriptionRole;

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


    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<RolesUsersModel> userRoles = new ArrayList<>();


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

    public RolesModel() {

    }

    public RolesModel(StatutsModel statuts, String libelleRole, String descriptionRole, UsersModel createdBy, UsersModel updatedBy) {
        this.statuts = statuts;
        this.libelleRole = libelleRole;
        this.descriptionRole = descriptionRole;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "RolesModel{" +
                "id=" + id +
                "ref=" + ref +
                ", statuts=" + statuts +
                ", libelleRole='" + libelleRole + '\'' +
                ", descriptionRole='" + descriptionRole + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", createdBy=" + createdBy +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
