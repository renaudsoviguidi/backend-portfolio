package com.gestion.admin_portfolio.informations_personnelles;

import com.gestion.admin_portfolio.enums.EnumGenre;
import jakarta.annotation.Nullable;
import jakarta.mail.Multipart;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.UniqueElements;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

@Data
public class InformationsPersonnellesDTO {

    private Long id;

    private String ref;

    private Long statutId;

    private Long etatCivilId;

    private Long paysId;

    private Long createdBy;

    private Long updatedBy;

    @NotBlank(message="Le titre est obligatoire")
    private String titreInformation;

    @NotBlank(message="Le nom est obligatoire")
    private String nomInformation;

    @NotBlank(message="Le prénom est obligatoire")
    private String prenomsInformation;

    @NotBlank(message="L'email est obligatoire")
    @Email(message="Format d'email invalide")
    private String emailInformation;

    @NotBlank(message="Le téléphone est obligatoire")
    private String telephoneInformation;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date ddnInformation;

    @NotBlank(message="Le genre est obligatoire")
    private String genreInformation;

    @Nullable
    private MultipartFile pathProfilInformation;

    @NotBlank(message="Le résumé est obligatoire")
    private String resumeInformation;

    private String villeInformation;

    private String adresseInformation;

    private String codePostalInformation;

    private String mobiliteInformation;

    private String permisInformation;
}
