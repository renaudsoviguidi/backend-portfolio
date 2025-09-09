package com.gestion.admin_portfolio.niveaux;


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
@Tag(name = "Niveaux", description = "Gestion des niveaux management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class NiveauxController {

    @Autowired
    NiveauxRepository niveauxRepository;

    @Autowired
    UsersRepository usersRepository;

    @Autowired
    StatutsRepository statutsRepository;

    /// Index
    @Operation(
            summary = "Liste des niveaux",
            description = "Endpoint permettant de récupérer la liste des niveaux.") /// - Description de l'endpoint
    @GetMapping("niveaux/index")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index() {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        /// - Obtenez la liste des niveaux
        List<NiveauxModel> niveaux = this.niveauxRepository.findAll(sort);
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, niveaux);
    }

    /// Show
    @Operation(
            summary = "Détails niveau",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à un niveau.")
    @GetMapping("niveaux/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        NiveauxModel niveau = (NiveauxModel) this.niveauxRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élélement n'existe pas :: " + ref));
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, niveau);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'un nouveau niveau",
            description = "Endpoint permettant d'enregistrer un nouveau niveau.")
    @PostMapping("niveaux/store")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> store(@Valid @RequestBody NiveauxDTO data) throws ResourceNotFoundException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("Élément non trouvé pour cet identifiant :: 1" ));

        NiveauxModel checkData = this.niveauxRepository.findFisrtByLibelleNiveau(data.getDescriptionNiveau());

        if (Objects.isNull(checkData)) {
            /// - Récupérer l'utilisateur connecté
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

            NiveauxModel niveaux = new NiveauxModel();
            niveaux.setLibelleNiveau(data.getLibelleNiveau());
            niveaux.setIsNiveauEuropeenNiveau(data.getIsNiveauEuropeenNiveau());
            niveaux.setDescriptionNiveau(data.getDescriptionNiveau());
            niveaux.setStatuts(statut);
            niveaux.setCreatedBy(get_user);
            niveaux.setUpdatedBy(get_user);
            this.niveauxRepository.save(niveaux);

            return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, niveaux);
        }else {
            return ResponseHandler.generateResponse("Le niveau existe déjà", HttpStatus.ALREADY_REPORTED, null);
        }
    }

    /// Update
    @Operation(
            summary = "Modification d'un niveau",
            description = "Endpoint permettant de modifier un niveau.")
    @PutMapping("niveaux/update")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> update(@Valid @RequestBody NiveauxDTO data) throws ResourceNotFoundException{
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findByLibelleStatutIgnoreCase("ACTIF").orElseThrow(() -> new ResourceNotFoundException("Le statut existe pas :: ACTIF"));

        NiveauxModel niveau = (NiveauxModel) this.niveauxRepository.findByRef(data.getRef()).orElse(null);

        if (niveau == null) {
            return ResponseHandler.generateResponse("Attention la ref de l'élément n'existe pas : " +data.getRef(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        NiveauxModel checkData = this.niveauxRepository.findFisrtByLibelleNiveauAndIdNot(data.getLibelleNiveau(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, checkData);
        }

        /// - Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        niveau.setLibelleNiveau(data.getLibelleNiveau());
        niveau.setIsNiveauEuropeenNiveau(data.getIsNiveauEuropeenNiveau());
        niveau.setDescriptionNiveau(data.getDescriptionNiveau());
        niveau.setStatuts(statut);
        niveau.setUpdatedBy(get_user);
        this.niveauxRepository.save(niveau);

        return ResponseHandler.generateResponse("Modification effectuée avec succès", HttpStatus.OK, niveau);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'un niveau",
            description = "Endpoint permettant de supprimer un niveau.")
    @DeleteMapping("niveaux/{ref}/delete")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> destroy(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException{
        NiveauxModel niveau = (NiveauxModel) this.niveauxRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        this.niveauxRepository.delete(niveau);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, niveau);
    }
}
