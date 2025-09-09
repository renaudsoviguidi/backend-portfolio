package com.gestion.admin_portfolio.langues;

import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.languesniveaux.LanguesNiveauxModel;
import com.gestion.admin_portfolio.languesniveaux.LanguesNiveauxRepository;
import com.gestion.admin_portfolio.niveaux.NiveauxDTO;
import com.gestion.admin_portfolio.niveaux.NiveauxModel;
import com.gestion.admin_portfolio.niveaux.NiveauxRepository;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import com.gestion.admin_portfolio.rolesusers.RolesUsersModel;
import com.gestion.admin_portfolio.statuts.StatutsModel;
import com.gestion.admin_portfolio.statuts.StatutsRepository;
import com.gestion.admin_portfolio.users.UsersModel;
import com.gestion.admin_portfolio.users.UsersRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Langues", description = "Gestion des langues management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class LanguesController {

    @Autowired
    LanguesRepository languesRepository;

    @Autowired
    UsersRepository usersRepository;

    @Autowired
    StatutsRepository statutsRepository;

    @Autowired
    NiveauxRepository niveauxRepository;

    @Autowired
    LanguesNiveauxRepository languesNiveauxRepository;

    /// Index
    @Operation(
            summary = "Liste des langues",
            description = "Endpoint permettant de récupérer la liste des langues.") /// - Description de l'endpoint
    @GetMapping("langues/index")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index() {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        /// - Obtenez la liste des langues
        List<LanguesModel> langues = this.languesRepository.findAll(sort);
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, langues);
    }

    /// Show
    @Operation(
            summary = "Détails langue",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à une langue.")
    @GetMapping("langues/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        LanguesModel langue = (LanguesModel) this.languesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élélement n'existe pas :: " + ref));
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, langue);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'une nouvelle langue",
            description = "Endpoint permettant d'enregistrer un nouvelle langue.")
    @PostMapping("langues/store")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> store(@Valid @RequestBody LanguesDTO data) throws ResourceNotFoundException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("Élément non trouvé pour cet identifiant :: 1" ));

        LanguesModel checkData = this.languesRepository.findFisrtByLibelleLangue(data.getLibelleLangue());

        if (Objects.isNull(checkData)) {
            /// - Récupérer l'utilisateur connecté
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

            /// - Enregistrer les données dans la table langues
            LanguesModel langues = new LanguesModel();
            langues.setLibelleLangue(data.getLibelleLangue());
            langues.setDescriptionLangue(data.getDescriptionLangue());
            langues.setStatuts(statut);
            langues.setCreatedBy(get_user);
            langues.setUpdatedBy(get_user);
            this.languesRepository.save(langues);

            /// - Enregistrer les niveaux correspondants à chaque langue

            /// - Récupérer l'id du niveau
            Long niveau_id = data.getNiveauId();

            /// - Vérifier si le niveau existe
            NiveauxModel niveau = this.niveauxRepository.findById(niveau_id).orElseThrow(() -> new ResourceNotFoundException("Le niveau n'existe pas :: " + niveau_id));

            /// - Enregistrer les données dans la table langues_niveaux
            LanguesNiveauxModel languesniveaux = new LanguesNiveauxModel();
            languesniveaux.setLangues(langues);
            languesniveaux.setNiveaux(niveau);
            languesniveaux.setCertificationLangueNiveau(data.getCertificationLangueNiveau());
            languesniveaux.setMentionLangueNiveau(data.getMentionLangueNiveau());
            this.languesNiveauxRepository.save(languesniveaux);

            return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, langues);
        }else {
            return ResponseHandler.generateResponse("La langue existe déjà", HttpStatus.ALREADY_REPORTED, null);
        }
    }

    /// Update
    @Operation(
            summary = "Modification d'une langue",
            description = "Endpoint permettant de modifier une langue.")
    @PutMapping("langues/update")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> update(@Valid @RequestBody LanguesDTO data) throws ResourceNotFoundException{
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findByLibelleStatutIgnoreCase("ACTIF").orElseThrow(() -> new ResourceNotFoundException("Le statut existe pas :: ACTIF"));

        LanguesModel langue = (LanguesModel) this.languesRepository.findByRef(data.getRef()).orElse(null);

        if (langue == null) {
            return ResponseHandler.generateResponse("Attention la ref de l'élément n'existe pas : " +data.getRef(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        LanguesModel checkData = this.languesRepository.findFisrtByLibelleLangueAndIdNot(data.getLibelleLangue(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, checkData);
        }

        /// - Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        langue.setLibelleLangue(data.getLibelleLangue());
        langue.setDescriptionLangue(data.getDescriptionLangue());
        langue.setStatuts(statut);
        langue.setUpdatedBy(get_user);
        this.languesRepository.save(langue);

        /// 1- Supprimer d'abord la langue niveau relié à la langue
        LanguesNiveauxModel langueNiveau = this.languesNiveauxRepository.findByLangues(langue);
        this.languesNiveauxRepository.delete(langueNiveau);

        /// - Créer une nouvelle instance pour la langue modifiée

        /// - Récupérer l'id du niveau
        Long niveau_id = data.getNiveauId();

        /// - Vérifier si le niveau existe
        NiveauxModel niveau = this.niveauxRepository.findById(niveau_id).orElseThrow(() -> new ResourceNotFoundException("Le niveau n'existe pas :: " + niveau_id));

        /// - Enregistrer les données dans la table langues_niveaux
        LanguesNiveauxModel languesniveaux = new LanguesNiveauxModel();
        languesniveaux.setLangues(langue);
        languesniveaux.setNiveaux(niveau);
        languesniveaux.setCertificationLangueNiveau(data.getCertificationLangueNiveau());
        languesniveaux.setMentionLangueNiveau(data.getMentionLangueNiveau());
        this.languesNiveauxRepository.save(languesniveaux);

        return ResponseHandler.generateResponse("Modification effectuée avec succès", HttpStatus.OK, niveau);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'une langue",
            description = "Endpoint permettant de supprimer une langue.")
    @DeleteMapping("langues/{ref}/delete")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> destroy(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException{
        LanguesModel langue = (LanguesModel) this.languesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        /// - Supprimer les instances de langue qui sont dans autres tables
        LanguesNiveauxModel langueNiveau = this.languesNiveauxRepository.findByLangues(langue);
        this.languesNiveauxRepository.delete(langueNiveau);

        /// - Supprimer maintenant la langue
        this.languesRepository.delete(langue);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, langue);
    }
}
