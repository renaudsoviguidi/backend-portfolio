package com.gestion.admin_portfolio.informations_personnelles;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.admin_portfolio.enums.EnumGenre;
import com.gestion.admin_portfolio.etats_civils.EtatsCivilsModel;
import com.gestion.admin_portfolio.languesniveaux.LanguesNiveauxModel;
import com.gestion.admin_portfolio.pays.PaysModel;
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
@Table(name = InformationsPersonnellesModel.TABLE_NAME)
public class InformationsPersonnellesModel {

    /// - Nom de table
    public static final String TABLE_NAME = "informations_personnelles";

    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Column(name = "ref", unique = true, updatable = false, nullable = false, length = 36)
    private String ref;

    @ManyToOne
    @JoinColumn(name = "statut_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ColumnDefault("1")
    private StatutsModel statuts;

    @Transient
    Long statutId;

    @ManyToOne
    @JoinColumn(name = "etat_civil_id", nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private EtatsCivilsModel etatscivils;

    @Transient
    Long etatCivilId;

    @ManyToOne
    @JoinColumn(name = "pays_id", nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private PaysModel pays;

    @Transient
    Long paysId;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UsersModel createdBy;

    @ManyToOne
    @JoinColumn(name = "updated_by", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UsersModel updatedBy;

    @Column(name="titre", nullable = false, length = 100)
    private String titreInformation;

    @Column(name="nom", nullable = false, length = 255)
    private String nomInformation;

    @Column(name="prenoms", nullable = false, length = 255)
    private String prenomsInformation;

    @Column(name="email", unique = true, nullable = false, length = 100)
    private String emailInformation;

    @Column(name="telephone", nullable = false, length = 100)
    private String telephoneInformation;

    @Column(name="ddn", nullable = true)
    private Date ddnInformation;

    @Column(name="genre", nullable = false)
    private EnumGenre genreInformation;

    @Column(name="path_profil", nullable = true)
    private String pathProfilInformation;

    @Column(name="resume", nullable = false)
    @Lob
    private String resumeInformation;

    @Column(name="ville", nullable = true, length = 100)
    private String villeInformation;

    @Column(name="adresse", nullable = true, length = 100)
    @Lob
    private String adresseInformation;

    @Column(name="code_postal", nullable = true, length = 100)
    private String codePostalInformation;

    @Column(name="mobilite", nullable = true, length = 100)
    private String mobiliteInformation;

    @Column(name="permis", nullable = true, length = 100)
    private String permisInformation;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Africa/Porto-Novo")
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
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

    public InformationsPersonnellesModel() {

    }

    public InformationsPersonnellesModel(String nomInformation, String prenomsInformation, String emailInformation, String telephoneInformation, Date ddnInformation, EnumGenre genreInformation, String pathProfilInformation, String resumeInformation, String villeInformation, String adresseInformation, String codePostalInformation, String permisInformation, String mobiliteInformation, StatutsModel statuts, PaysModel pays, EtatsCivilsModel etatscivils, UsersModel createdBy, UsersModel updatedBy) {
        this.nomInformation = nomInformation;
        this.prenomsInformation = prenomsInformation;
        this.emailInformation = emailInformation;
        this.telephoneInformation = telephoneInformation;
        this.ddnInformation = ddnInformation;
        this.genreInformation = genreInformation;
        this.pathProfilInformation = pathProfilInformation;
        this.resumeInformation = resumeInformation;
        this.villeInformation = villeInformation;
        this.adresseInformation = adresseInformation;
        this.codePostalInformation = codePostalInformation;
        this.permisInformation = permisInformation;
        this.mobiliteInformation = mobiliteInformation;
        this.statuts = statuts;
        this.pays = pays;
        this.etatscivils = etatscivils;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "InformationsPersonnellesModel{" +
                "id=" + id +
                "ref=" + ref +
                "nomInformation=" + nomInformation +
                "prenomsInformation=" + prenomsInformation +
                "emailInformation=" + emailInformation +
                "telephoneInformation=" + telephoneInformation +
                "ddnInformation=" + ddnInformation +
                "genreInformation=" + genreInformation +
                "pathProfilInformation=" + pathProfilInformation +
                "resumeInformation=" + resumeInformation +
                "villeInformation=" + villeInformation +
                "adresseInformation=" + adresseInformation +
                "codePostalInformation=" + codePostalInformation +
                "permisInformation=" + permisInformation +
                "mobiliteInformation=" + mobiliteInformation +
                ", statuts=" + statuts +
                ", pays=" + pays +
                ", etatscivils=" + etatscivils +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", createdBy=" + createdBy +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
