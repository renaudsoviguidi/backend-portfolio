package com.gestion.admin_portfolio.informations_personnelles;

import com.gestion.admin_portfolio.enums.EnumGenre;
import com.gestion.admin_portfolio.etats_civils.EtatsCivilsModel;
import com.gestion.admin_portfolio.etats_civils.EtatsCivilsRepository;
import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.pays.PaysModel;
import com.gestion.admin_portfolio.pays.PaysRepository;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import com.gestion.admin_portfolio.statuts.StatutsModel;
import com.gestion.admin_portfolio.statuts.StatutsRepository;
import com.gestion.admin_portfolio.users.UsersModel;
import com.gestion.admin_portfolio.users.UsersRepository;
import com.gestion.admin_portfolio.utils.Constantes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.ServletContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Informations personnelles", description = "Gestion des infotmatons personnelles management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class InformationsPersonnellesController {

    @Autowired
    InformationsPersonnellesRepository informationsPersonnellesRepository;

    @Autowired
    UsersRepository usersRepository;

    @Autowired
    StatutsRepository statutsRepository;

    @Autowired
    PaysRepository paysRepository;

    @Autowired
    EtatsCivilsRepository etatsCivilsRepository;

    @Autowired
    private ServletContext context;

    /// Index
    @Operation(
            summary = "Liste des informations personnelles",
            description = "Endpoint permettant de récupérer la liste des informations personnelles.") /// - Description de l'endpoint
    @GetMapping("infos-personnelles/index")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index() {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        /// - Obtenez la liste des informations personnelles
        List<InformationsPersonnellesModel> infos_personnelles = this.informationsPersonnellesRepository.findAll(sort);
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, infos_personnelles);
    }

    /// Show
    @Operation(
            summary = "Détails information personnelle",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à une information personnelle.")
    @GetMapping("infos-personnelles/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        InformationsPersonnellesModel info_personnelle = (InformationsPersonnellesModel) this.informationsPersonnellesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élélement n'existe pas :: " + ref));
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, info_personnelle);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'une nouvelle information personnelle",
            description = "Endpoint permettant d'enregistrer une nouvelle information personnelle.")
    @PostMapping("infos-personnelles/store")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> store(@Valid @ModelAttribute InformationsPersonnellesDTO data, @RequestParam(value = "pathProfilInformation", required = false) MultipartFile pathProfilInformation) throws ResourceNotFoundException, IOException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("Élément non trouvé pour cet identifiant :: 1" ));

        PaysModel pays = null;
        if (data.getPaysId() != null) {
            pays = this.paysRepository.findById(data.getPaysId()).orElseThrow(() -> new ResourceNotFoundException("Le pays n'existe pas : " + data.getPaysId()));
        }

        EtatsCivilsModel etat_civil = null;
        if (data.getEtatCivilId() != null) {
            etat_civil = this.etatsCivilsRepository.findById(data.getEtatCivilId()).orElseThrow(() -> new ResourceNotFoundException("L'état civil n'existe pas : " + data.getEtatCivilId()));
        }

        InformationsPersonnellesModel checkData = this.informationsPersonnellesRepository.findFisrtByEmailInformation(data.getEmailInformation());

        if (Objects.isNull(checkData)) {

            // Vérifier s'il existe déjà une instance
            InformationsPersonnellesModel existing = this.informationsPersonnellesRepository.findFirstByOrderByIdAsc();
            if (existing != null) {
                return ResponseHandler.generateResponse("Il existe déjà une instance de information personnelle dans la base !!!", HttpStatus.ALREADY_REPORTED, null);
            }

            /// - Récupérer l'utilisateur connecté
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

            /// - Methode de formatage du nom du fichier et de validation du fichier envoyé
            String nameProfil = null;
            /// - Construisez le chemin du fichier
            Path root = Paths.get(Constantes.FILES_PROFILS_FOLDER);
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }

            String filePath = null;
            try {
                if (pathProfilInformation != null && !pathProfilInformation.isEmpty()) {
                    /// - Vérifiez l'extension de fichier
                    String[] allowedfileExtension = {"jpeg", "jpg", "webp", "png"};
                    String extensionImage = StringUtils.getFilenameExtension(pathProfilInformation.getOriginalFilename());

                    if (extensionImage != null && Arrays.asList(allowedfileExtension).contains(extensionImage.toLowerCase())) {

                        /// - Formattez le nom de l'image à enregistrée
                        nameProfil = "photo_profil_" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date()) + "." + extensionImage;

                        /// - Construisez le chemin complet du fichier
                        filePath = root + "/" + nameProfil;

                        /// - Enregistrez l'image dans un répertoire
                        Files.copy(pathProfilInformation.getInputStream(), root.resolve(nameProfil), StandardCopyOption.REPLACE_EXISTING);
                    } else {
                        return ResponseHandler.generateResponse("Echec de l'enregistrement. Format du document interdit", HttpStatus.OK, null);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            InformationsPersonnellesModel informations_personnelles = new InformationsPersonnellesModel();
            informations_personnelles.setTitreInformation(data.getTitreInformation());
            informations_personnelles.setNomInformation(data.getNomInformation());
            informations_personnelles.setPrenomsInformation(data.getPrenomsInformation());
            informations_personnelles.setEmailInformation(data.getEmailInformation());
            informations_personnelles.setTelephoneInformation(data.getTelephoneInformation());
            informations_personnelles.setDdnInformation(data.getDdnInformation());
            informations_personnelles.setAdresseInformation(data.getAdresseInformation());
            informations_personnelles.setGenreInformation(EnumGenre.valueOf(data.getGenreInformation()));
            informations_personnelles.setResumeInformation(data.getResumeInformation());
            informations_personnelles.setVilleInformation(data.getVilleInformation());
            informations_personnelles.setCodePostalInformation(data.getCodePostalInformation());
            informations_personnelles.setPermisInformation(data.getPermisInformation());
            informations_personnelles.setMobiliteInformation(data.getMobiliteInformation());
            informations_personnelles.setPathProfilInformation(filePath);
            informations_personnelles.setStatuts(statut);
            informations_personnelles.setPays(pays);
            informations_personnelles.setEtatscivils(etat_civil);
            informations_personnelles.setCreatedBy(get_user);
            informations_personnelles.setUpdatedBy(get_user);
            this.informationsPersonnellesRepository.save(informations_personnelles);

            return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, informations_personnelles);
        }else {
            return ResponseHandler.generateResponse("L'information personnelle existe déjà", HttpStatus.ALREADY_REPORTED, null);
        }
    }

    /// Update
    @Operation(
            summary = "Modification d'un réseau social",
            description = "Endpoint permettant de modifier un réseau social.")
    @PutMapping("infos-personnelles/update")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> update(@Valid @ModelAttribute InformationsPersonnellesDTO data, @RequestParam(value = "pathProfilInformation", required = false) MultipartFile pathProfilInformation) throws ResourceNotFoundException, IOException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findByLibelleStatutIgnoreCase("ACTIF").orElseThrow(() -> new ResourceNotFoundException("Le statut existe pas :: ACTIF"));

        PaysModel pays = null;
        if (data.getPaysId() != null) {
            pays = this.paysRepository.findById(data.getPaysId()).orElseThrow(() -> new ResourceNotFoundException("Le pays n'existe pas : " + data.getPaysId()));
        }

        EtatsCivilsModel etat_civil = null;
        if (data.getEtatCivilId() != null) {
            etat_civil = this.etatsCivilsRepository.findById(data.getEtatCivilId()).orElseThrow(() -> new ResourceNotFoundException("L'état civil n'existe pas : " + data.getEtatCivilId()));
        }
        InformationsPersonnellesModel info_personnelle = (InformationsPersonnellesModel) this.informationsPersonnellesRepository.findByRef(data.getRef()).orElse(null);
        System.out.println("Ref envoyée : " + info_personnelle);
        if (info_personnelle == null) {
            return ResponseHandler.generateResponse("Attention la ref de l'élément n'existe pas : " + data.getRef(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        InformationsPersonnellesModel checkData = this.informationsPersonnellesRepository.findFisrtByEmailInformationAndIdNot(data.getEmailInformation(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, checkData);
        }

        /// - Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

        /// - Methode de formatage du nom du fichier et de validation du fichier envoyé
        String nameProfil = null;
        /// - Construisez le chemin complet du fichier
        Path root = Paths.get(Constantes.FILES_PROFILS_FOLDER);
        if (!Files.exists(root)) {
            Files.createDirectories(root);
        }
        String filePath = null;
        try {
            if (pathProfilInformation != null && !pathProfilInformation.isEmpty()) {
                /// - Vérifiez l'extension de fichier
                String[] allowedfileExtension = {"jpeg", "jpg", "webp", "png"};
                String extensionImage = StringUtils.getFilenameExtension(pathProfilInformation.getOriginalFilename());

                if (extensionImage != null && Arrays.asList(allowedfileExtension).contains(extensionImage.toLowerCase())) {

                    /// - Formattez le nom de l'image à enregistrée
                    nameProfil = "photo_profil_" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date()) + "." + extensionImage;

                    /// - Construisez le chemin complet du fichier
                    filePath = root + "/" + nameProfil;

                    /// - Enregistrez l'image dans un répertoire
                    Files.copy(pathProfilInformation.getInputStream(), root.resolve(nameProfil), StandardCopyOption.REPLACE_EXISTING);

                    /// - Supprimez l'ancienne photo si elleexiste
                    if (info_personnelle.getPathProfilInformation() != null) {
                        String oldFilePath = root + "/" + info_personnelle.getPathProfilInformation();
                        Files.deleteIfExists(Paths.get(oldFilePath));
                    }
                    info_personnelle.setPathProfilInformation(filePath);
                } else {
                    return ResponseHandler.generateResponse("Echec de l'enregistrement. Format du document interdit", HttpStatus.OK, null);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        info_personnelle.setTitreInformation(data.getTitreInformation());
        info_personnelle.setNomInformation(data.getNomInformation());
        info_personnelle.setPrenomsInformation(data.getPrenomsInformation());
        info_personnelle.setEmailInformation(data.getEmailInformation());
        info_personnelle.setTelephoneInformation(data.getTelephoneInformation());
        info_personnelle.setDdnInformation(data.getDdnInformation());
        info_personnelle.setAdresseInformation(data.getAdresseInformation());
        info_personnelle.setGenreInformation(EnumGenre.valueOf(data.getGenreInformation()));
        info_personnelle.setResumeInformation(data.getResumeInformation());
        info_personnelle.setVilleInformation(data.getVilleInformation());
        info_personnelle.setCodePostalInformation(data.getCodePostalInformation());
        info_personnelle.setPermisInformation(data.getPermisInformation());
        info_personnelle.setMobiliteInformation(data.getMobiliteInformation());
        info_personnelle.setStatuts(statut);
        info_personnelle.setPays(pays);
        info_personnelle.setEtatscivils(etat_civil);
        info_personnelle.setCreatedBy(get_user);
        info_personnelle.setUpdatedBy(get_user);
        this.informationsPersonnellesRepository.save(info_personnelle);

        return ResponseHandler.generateResponse("Modification effectuée avec succès", HttpStatus.OK, info_personnelle);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'une information personnelle",
            description = "Endpoint permettant de supprimer une information personnelle.")
    @DeleteMapping("infos-personnelles/{ref}/delete")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> destroy(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException{
        InformationsPersonnellesModel info_personnelle = (InformationsPersonnellesModel) this.informationsPersonnellesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        this.informationsPersonnellesRepository.delete(info_personnelle);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, info_personnelle);
    }

}
