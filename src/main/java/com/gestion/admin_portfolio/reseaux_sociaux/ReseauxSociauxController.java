package com.gestion.admin_portfolio.reseaux_sociaux;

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
@Tag(name = "Réseaux", description = "Gestion des réseaux sociaux management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class ReseauxSociauxController {

    @Autowired
    ReseauxSociauxRepository reseauxRepository;

    @Autowired
    StatutsRepository statutsRepository;

    @Autowired
    UsersRepository usersRepository;

    /// Index
    @Operation(
            summary = "Liste des réseaux sociaux",
            description = "Endpoint permettant de récupérer la liste des réseaux sociaux.") /// - Description de l'endpoint
    @GetMapping("reseaux-sociaux/index")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index() {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        /// - Obtenez la liste des réseaux sociaux
        List<ReseauxSociauxModel> reseaux_sociaux = this.reseauxRepository.findAll(sort);
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, reseaux_sociaux);
    }

    /// Show
    @Operation(
            summary = "Détails réseau social",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à un réseau social.")
    @GetMapping("reseaux-sociaux/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        ReseauxSociauxModel reseau_social = (ReseauxSociauxModel) this.reseauxRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élélement n'existe pas :: " + ref));
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, reseau_social);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'un nouveau réseau social",
            description = "Endpoint permettant d'enregistrer un nouveau réseau social.")
    @PostMapping("reseaux-sociaux/store")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> store(@Valid @RequestBody ReseauxSociauxDTO data) throws ResourceNotFoundException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("Élément non trouvé pour cet identifiant :: 1" ));

        ReseauxSociauxModel checkData = this.reseauxRepository.findFisrtByLibelleReseau(data.getLibelleReseau());

        if (Objects.isNull(checkData)) {
            /// - Récupérer l'utilisateur connecté
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

            ReseauxSociauxModel reseaux_sociaux = new ReseauxSociauxModel();
            reseaux_sociaux.setLibelleReseau(data.getLibelleReseau());
            reseaux_sociaux.setDescriptionReseau(data.getDescriptionReseau());
            reseaux_sociaux.setUrlReseau(data.getUrlReseau());
            reseaux_sociaux.setStatuts(statut);
            reseaux_sociaux.setCreatedBy(get_user);
            reseaux_sociaux.setUpdatedBy(get_user);
            this.reseauxRepository.save(reseaux_sociaux);

            return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, reseaux_sociaux);
        }else {
            return ResponseHandler.generateResponse("Le réseau social existe déjà", HttpStatus.ALREADY_REPORTED, null);
        }
    }

    /// Update
    @Operation(
            summary = "Modification d'un réseau social",
            description = "Endpoint permettant de modifier un réseau social.")
    @PutMapping("reseaux-sociaux/update")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> update(@Valid @RequestBody ReseauxSociauxDTO data) throws ResourceNotFoundException{
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findByLibelleStatutIgnoreCase("ACTIF").orElseThrow(() -> new ResourceNotFoundException("Le statut existe pas :: ACTIF"));

        ReseauxSociauxModel reseau_social = (ReseauxSociauxModel) this.reseauxRepository.findByRef(data.getRef()).orElse(null);

        if (reseau_social == null) {
            return ResponseHandler.generateResponse("Attention la ref de l'élément n'existe pas : " +data.getRef(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        ReseauxSociauxModel checkData = this.reseauxRepository.findFisrtByLibelleReseauAndIdNot(data.getLibelleReseau(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, checkData);
        }

        /// - Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        reseau_social.setLibelleReseau(data.getLibelleReseau());
        reseau_social.setUrlReseau(data.getUrlReseau());
        reseau_social.setDescriptionReseau(data.getDescriptionReseau());
        reseau_social.setStatuts(statut);
        reseau_social.setUpdatedBy(get_user);
        this.reseauxRepository.save(reseau_social);

        return ResponseHandler.generateResponse("Modification effectuée avec succès", HttpStatus.OK, reseau_social);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'un réseau social",
            description = "Endpoint permettant de supprimer un réseau social.")
    @DeleteMapping("reseaux-sociaux/{ref}/delete")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> destroy(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException{
        ReseauxSociauxModel reseau_social = (ReseauxSociauxModel) this.reseauxRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        this.reseauxRepository.delete(reseau_social);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, reseau_social);
    }
}
