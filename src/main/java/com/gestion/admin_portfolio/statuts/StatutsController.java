package com.gestion.admin_portfolio.statuts;

import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Statuts", description = "Gestion des statuts management APIs") ///- Nom du module sur swagger
@RequestMapping("api/")
public class StatutsController {

    @Autowired
    StatutsRepository statutsRepository;

    /// Index
    @Operation(
            summary = "Liste des statuts",
            description = "Endpoint permettant de récupérer la liste des statuts.") /// - Description de l'endpoint
    @GetMapping("statuts")
    public ResponseEntity<Object> index(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {

        /// - Créez un objet PageRequest pour la pagination
        PageRequest pageable = PageRequest.of(page, size, Sort.Direction.DESC, "id");

        /// - Utilisez le repository pour récupérer une page des statuts
        Page<StatutsModel> pageStatuts = statutsRepository.findAll(pageable);

        /// - Obtenez la liste des statuts de la page actuelle
        List<StatutsModel> statuts = pageStatuts.getContent();

        long totalElements = pageStatuts.getTotalElements();
        int totalPages = pageStatuts.getTotalPages();

        Map<String, Object> response = new HashMap<>();
        response.put("statuts", statuts);
        response.put("totalElements", totalElements);
        response.put("totalPages", totalPages);
        response.put("currentPage", page);

        return ResponseHandler.generateResponse("success", HttpStatus.OK, response);
    }

    /// Show
    @Operation(
            summary = "Détails statut",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à un statut.")
    @GetMapping("statuts/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        StatutsModel statut = (StatutsModel) this.statutsRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("Element not found for this id :: " + ref));
        return ResponseHandler.generateResponse("Retrieved", HttpStatus.OK, statut);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'un nouveau statut",
            description = "Endpoint permettant d'enregistrer un nouveau statut.")
    @PostMapping("statuts")
    public ResponseEntity<Object> store(@Valid @RequestBody StatutsDTO data) {
        /// Vérifier si la donnée existe déjà
        StatutsModel checkData = this.statutsRepository.findFirstByLibelleStatut(data.getLibelleStatut());
        if (Objects.isNull(checkData)) {
            StatutsModel statuts = new StatutsModel();
            statuts.setLibelleStatut(data.getLibelleStatut().toUpperCase());
            statuts.setDescriptionStatut(data.getDescriptionStatut());
            this.statutsRepository.save(statuts);

            return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, null);
        }else {
            return ResponseHandler.generateResponse("Le statut existe déjà", HttpStatus.ALREADY_REPORTED, null);
        }
    }

    /// Update
    @Operation(
            summary = "Modification du statut",
            description = "Endpoint permettant de modifier un statut.")
    @PutMapping("statuts/update")
    public ResponseEntity<Object> update(@Valid @RequestBody StatutsDTO data) {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = (StatutsModel) this.statutsRepository.findByRef(data.getRef()).orElse(null);

        if (statut == null) {
            return ResponseHandler.generateResponse("La référence de l'élément n'existe pas : " +data.getRef(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        StatutsModel checkData = this.statutsRepository.findFirstByLibelleStatutAndIdNot(data.getLibelleStatut(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, data);
        }

        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        statut.setLibelleStatut(data.getLibelleStatut().toUpperCase());
        statut.setDescriptionStatut(data.getDescriptionStatut());
        this.statutsRepository.save(statut);

        return ResponseHandler.generateResponse("Modification effectuée avec succès.", HttpStatus.OK, null);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'un statut",
            description = "Endpoint permettant de supprimer un statut.")
    @DeleteMapping("statuts/{ref}/delete")
    public ResponseEntity<Object> delete(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException {
        StatutsModel statut = (StatutsModel) this.statutsRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        this.statutsRepository.delete(statut);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, "");
    }
}
