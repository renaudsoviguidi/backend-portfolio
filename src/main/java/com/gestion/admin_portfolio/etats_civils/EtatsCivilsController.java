package com.gestion.admin_portfolio.etats_civils;

import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.responses.ResponseHandler;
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
@Tag(name = "États Civils", description = "Gestion des états civils management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class EtatsCivilsController {

    @Autowired
    EtatsCivilsRepository etatsCivilsRepository;

    @Autowired
    StatutsRepository statutsRepository;

    @Autowired
    UsersRepository usersRepository;

    /// Index
    @Operation(
            summary = "Liste des états civils",
            description = "Endpoint permettant de récupérer la liste des états civils.") /// - Description de l'endpoint
    @GetMapping("etats-civils/index")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index() {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        /// - Obtenez la liste des états civils
        List<EtatsCivilsModel> etats_civils = this.etatsCivilsRepository.findAll(sort);
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, etats_civils);
    }

    /// Show
    @Operation(
            summary = "Détails état civil",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à un état civil.")
    @GetMapping("etats-civils/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        EtatsCivilsModel etat_civil = (EtatsCivilsModel) this.etatsCivilsRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élélement n'existe pas :: " + ref));
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, etat_civil);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'un nouveau état civil",
            description = "Endpoint permettant d'enregistrer un nouveau état civil.")
    @PostMapping("etats-civils/store")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> store(@Valid @RequestBody EtatsCivilsDTO data) throws ResourceNotFoundException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("Élément non trouvé pour cet identifiant :: 1" ));

        EtatsCivilsModel checkData = this.etatsCivilsRepository.findFisrtByLibelleEtatCivil(data.getLibelleEtatCivil());

        if (Objects.isNull(checkData)) {
            /// - Récupérer l'utilisateur connecté
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

            EtatsCivilsModel etats_civils = new EtatsCivilsModel();
            etats_civils.setLibelleEtatCivil(data.getLibelleEtatCivil());
            etats_civils.setDescriptionEtatCivil(data.getDescriptionEtatCivil());
            etats_civils.setStatuts(statut);
            etats_civils.setCreatedBy(get_user);
            etats_civils.setUpdatedBy(get_user);
            this.etatsCivilsRepository.save(etats_civils);

            return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, etats_civils);
        }else {
            return ResponseHandler.generateResponse("L'état civil existe déjà", HttpStatus.ALREADY_REPORTED, null);
        }
    }

    /// Update
    @Operation(
            summary = "Modification d'un état civil",
            description = "Endpoint permettant de modifier un état civil.")
    @PutMapping("etats-civils/update")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> update(@Valid @RequestBody EtatsCivilsDTO data) throws ResourceNotFoundException{
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findByLibelleStatutIgnoreCase("ACTIF").orElseThrow(() -> new ResourceNotFoundException("Le statut existe pas :: ACTIF"));

        EtatsCivilsModel etat_civil = (EtatsCivilsModel) this.etatsCivilsRepository.findByRef(data.getRef()).orElse(null);

        if (etat_civil == null) {
            return ResponseHandler.generateResponse("Attention la ref de l'élément n'existe pas : " +data.getRef(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        EtatsCivilsModel checkData = this.etatsCivilsRepository.findFisrtByLibelleEtatCivilAndIdNot(data.getLibelleEtatCivil(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, data);
        }

        /// - Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        etat_civil.setLibelleEtatCivil(data.getLibelleEtatCivil());
        etat_civil.setDescriptionEtatCivil(data.getDescriptionEtatCivil());
        etat_civil.setStatuts(statut);
        etat_civil.setUpdatedBy(get_user);
        this.etatsCivilsRepository.save(etat_civil);

        return ResponseHandler.generateResponse("Modification effectuée avec succès", HttpStatus.OK, etat_civil);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'un état civil",
            description = "Endpoint permettant de supprimer un état civil.")
    @DeleteMapping("etats-civils/{ref}/delete")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> destroy(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException{
        EtatsCivilsModel etat_civil = (EtatsCivilsModel) this.etatsCivilsRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        this.etatsCivilsRepository.delete(etat_civil);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, etat_civil);
    }

}
