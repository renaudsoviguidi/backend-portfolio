package com.gestion.admin_portfolio.roles;

import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import com.gestion.admin_portfolio.statuts.StatutsModel;
import com.gestion.admin_portfolio.statuts.StatutsRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Roles", description = "Gestion des roles management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class RolesController {

    @Autowired
    RolesRepository rolesRepository;

    @Autowired
    StatutsRepository statutsRepository;

    /// Index
    @Operation(
            summary = "Liste des rôles",
            description = "Endpoint permettant de récupérer la liste des rôles.") /// - Description de l'endpoint
    @GetMapping("roles")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {

        /// - Créez un objet PageRequest pour la pagination
        PageRequest pageable = PageRequest.of(page, size, Sort.Direction.DESC, "id");

        /// - Utilisez le repository pour récupérer une page des rôles
        Page<RolesModel> pageRoles = rolesRepository.findAll(pageable);

        /// - Obtenez la liste des rôles de la page actuelle
        List<RolesModel> roles = pageRoles.getContent();

        long totalElements = pageRoles.getTotalElements();
        int totalPages = pageRoles.getTotalPages();

        Map<String, Object> response = new HashMap<>();
        response.put("roles", roles);
        response.put("totalElements", totalElements);
        response.put("totalPages", totalPages);
        response.put("currentPage", page);

        return ResponseHandler.generateResponse("success", HttpStatus.OK, response);
    }

    /// Show
    @Operation(
            summary = "Détails rôle",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à un rôle.")
    @GetMapping("roles/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        RolesModel role = (RolesModel) this.rolesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élélement n'existe pas :: " + ref));
        return ResponseHandler.generateResponse("Retrieved", HttpStatus.OK, role);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'un nouveau rôle",
            description = "Endpoint permettant d'enregistrer un nouveau rôle.")
    @PostMapping("roles")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> store(@Valid @RequestBody RolesDTO data) throws ResourceNotFoundException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("Élément non trouvé pour cet identifiant :: 1" ));

        RolesModel checkData = this.rolesRepository.findFisrtByLibelleRole(data.getLibelleRole());

        if (Objects.isNull(checkData)) {
            RolesModel roles = new RolesModel();
            roles.setLibelleRole(data.getLibelleRole().toUpperCase());
            roles.setDescriptionRole(data.getDescriptionRole());
            roles.setStatuts(statut);
            this.rolesRepository.save(roles);

            return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, null);
        }else {
            return ResponseHandler.generateResponse("Le rôle existe déjà", HttpStatus.ALREADY_REPORTED, null);
        }
    }

    /// Update
    @Operation(
            summary = "Modification d'un rôle",
            description = "Endpoint permettant de modifier un rôle.")
    @PutMapping("roles/update")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> update(@Valid @RequestBody RolesDTO data) throws ResourceNotFoundException{
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findByLibelleStatutIgnoreCase("ACTIF").orElseThrow(() -> new ResourceNotFoundException("Le statut existe pas :: ACTIF"));

        RolesModel role = (RolesModel) this.rolesRepository.findByRef(data.getRef()).orElse(null);

        if (role == null) {
            return ResponseHandler.generateResponse("Attention l'id de l'élément n'existe pas : " +data.getId(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        RolesModel checkData = this.rolesRepository.findFisrtByLibelleRoleAndIdNot(data.getLibelleRole(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, data);
        }

        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        role.setLibelleRole(data.getLibelleRole().toUpperCase());
        role.setDescriptionRole(data.getDescriptionRole());
        role.setStatuts(statut);
        this.rolesRepository.save(role);

        return ResponseHandler.generateResponse("Modification effectuée avec succès", HttpStatus.OK, null);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'un rôle",
            description = "Endpoint permettant de supprimer un rôle.")
    @DeleteMapping("roles/{ref}/delete")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> delete(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException{
        RolesModel role = (RolesModel) this.rolesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        this.rolesRepository.delete(role);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, "");
    }

    /// Count
    @Operation(
            summary = "Nombre de rôles",
            description = "Endpoint permettant de récupérer le nombre de rôles enregistrés dans la base de données.")
    @GetMapping("/roles/count")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> countRoles() {
        Long rolesCount = this.rolesRepository.count();
        return ResponseHandler.generateResponse("Success", HttpStatus.OK, rolesCount);
    }
}
