package com.gestion.admin_portfolio.pays;

import com.gestion.admin_portfolio.users.UsersModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
@Data
@Entity
@Table(name = PaysModel.TABLE_NAME)
public class PaysModel {
    // Table name
    public static final String TABLE_NAME = "pays";

    // liste des attributs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Pays Id", example = "1")
    private Long id;

    @Column(name="nom_pays", nullable = false, columnDefinition = "TEXT")
    @Schema(description = "Nom du pays", example = "- - -")
    private String nompaysPays;

    @Column(name="code_iso", nullable = true, columnDefinition = "TEXT")
    @Schema(description = "Code ISO du pays", example = "- - -")
    private String codeisoPays;

    @Column(name="code_iso_tree", nullable = true, columnDefinition = "TEXT")
    @Schema(description = "Code ISO Tree du pays", example = "- - -")
    private String codeisotreePays;

    @Column(name="indicatif", nullable = true, length = 255)
    @Schema(description = "Indicatif du pays", example = "- - -")
    private String indicatifPays;

    @Column(name="nationalite", nullable = true, columnDefinition = "TEXT")
    @Schema(description = "Nationalité", example = "- - -")
    private String nationalitePays;

    @Column(name="flag", nullable = true, columnDefinition = "TEXT")
    @Schema(description = "Flag du pays", example = "- - -")
    private String flagPays;

    @Column(name="coordonnee_maps", nullable = true, columnDefinition = "TEXT")
    @Schema(description = "Coordonnee Maps du pays", example = "- - -")
    private String coordonneemapsPays;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    @Schema(description = "Date d'enregistrement", example = "- - -")
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
    @Schema(description = "Date de modification", example = "- - -")
    private Date updatedAt;

    @ManyToOne
    @JoinColumn(name = "updated_by", nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Schema(description = "Modifié par", example = "- - -")
    private UsersModel updatedBy;

    @PrePersist
    public void prePersist() {
        Date currentDate = new Date();
        createdAt = currentDate;
        updatedAt = currentDate;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }

    public PaysModel() {}

    public PaysModel(String nompaysPays, String codeisoPays, String codeisotreePays, String indicatifPays, String nationalitePays, String flagPays, String coordonneemapsPays, UsersModel updatedBy) {
        this.nompaysPays = nompaysPays;
        this.codeisoPays = codeisoPays;
        this.codeisotreePays = codeisotreePays;
        this.indicatifPays = indicatifPays;
        this.nationalitePays = nationalitePays;
        this.flagPays = flagPays;
        this.coordonneemapsPays = coordonneemapsPays;
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "PaysModel{" +
                "id=" + id +
                ", nompaysPays=" + nompaysPays +
                ", codeisoPays=" + codeisoPays +
                ", codeisotreePays=" + codeisotreePays +
                ", indicatifPays=" + indicatifPays +
                ", nationalitePays=" + nationalitePays +
                ", flagPays=" + flagPays +
                ", coordonneemapsPays=" + coordonneemapsPays +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", updatedBy=" + updatedBy +
                '}';
    }
}
