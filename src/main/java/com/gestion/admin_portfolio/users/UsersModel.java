package com.gestion.admin_portfolio.users;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.admin_portfolio.roles.RolesModel;
import com.gestion.admin_portfolio.rolesusers.RolesUsersModel;
import com.gestion.admin_portfolio.statuts.StatutsModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.*;

@Data
@Entity
@Table(name = UsersModel.TABLE_NAME)
public class UsersModel {

    /// - Nom de la table
    public static final String TABLE_NAME = "users";

    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Id de l'utilisateur", example = "1")
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    @Schema(description = "Référence sécurisée du rôle", example = "50b507fd-d472-48f6-8808-d0839fe10de4")
    private String ref;

    @Column(name = "email", nullable = true, length = 255)
    @Schema(description = "Email de l'utilisateur")
    private String email;

    @Column(name = "username", nullable = false, length = 255)
    @NotBlank
    @Schema(description = "Nom d'utilisateur (username) de l'utilisateur")
    private String username;

    @Column(name = "nom", nullable = false, length = 255)
    @Schema(description = "Nom de l'utilisateur")
    private String nom;

    @Column(name = "prenoms", nullable = false, length = 255)
    @Schema(description = "Prénom(s) de l'utilisateur")
    private String prenoms;

    @Column(name = "telephone", nullable = true, length = 255)
    @Schema(description = "Téléphone de l'utilisateur")
    private String telephone;

    @Column(name = "password", nullable = false)
    @NotBlank
    @Schema(description = "Mot de passe de l'utilisateur")
    private String password;

    @Column(name = "is_active")
    @Schema(description = "Compte active")
    private Boolean is_active;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    @Schema(description = "Date d'enregistrement")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Africa/Porto-Novo")
    private Date createdAt;

    @ManyToOne
    @JoinColumn(name = "created_by")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Schema(description = "Créé par")
    private UsersModel createdBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
    @Schema(description = "Date de modification")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Africa/Porto-Novo")
    private Date updatedAt;

    @ManyToOne
    @JoinColumn(name = "updated_by", nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Schema(description = "Modifié par")
    private UsersModel updatedBy;

    @ManyToOne
    @JoinColumn(name = "statut_id", nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ColumnDefault("1")
    @Schema(description = "Statut de l'utilisateur")
    private StatutsModel statuts;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<RolesUsersModel> roles= new ArrayList<>();

    @Transient
    private List<RolesUsersModel> listeRoles;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rolesusers",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<RolesModel> rolesModel = new HashSet<>();


    @PrePersist
    public void prePersist() {
        Date currentDate = new Date();
        createdAt = currentDate;
        updatedAt = currentDate;
        is_active = true;

        /// - Ajout du champ ref à chaque enregistrement
        if (ref == null) {
            ref = UUID.randomUUID().toString();
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }

    public UsersModel() {
    }

    public UsersModel(String email, String username, String nom, String prenoms, String telephone, String password, UsersModel createdBy, UsersModel updatedBy) {
        this.email = email;
        this.username = username;
        this.nom = nom;
        this.prenoms = prenoms;
        this.telephone = telephone;
        this.password = password;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "UsersModel{" +
                "id=" + id +
                "ref=" + ref +
                ", email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", nom='" + nom + '\'' +
                ", prenoms='" + prenoms + '\'' +
                ", telephone='" + telephone + '\'' +
                ", password='" + password + '\'' +
                ", is_active=" + is_active +
                ", createdAt=" + createdAt +
                ", createdBy=" + createdBy +
                ", updatedAt=" + updatedAt +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
