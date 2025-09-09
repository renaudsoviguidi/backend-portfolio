package com.gestion.admin_portfolio.competences;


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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Compétences", description = "Gestion des compétences management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class CompetencesController {

    @Autowired
    CompetencesRepository competencesRepository;

    @Autowired
    StatutsRepository statutsRepository;

    @Autowired
    UsersRepository usersRepository;

    /// Index
    @Operation(
            summary = "Liste des compétences",
            description = "Endpoint permettant de récupérer la liste des compétences.") /// - Description de l'endpoint
    @GetMapping("competences/index")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index() {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        /// - Obtenez la liste des compétences
        List<CompetencesModel> competences = this.competencesRepository.findAll(sort);
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, competences);
    }

    /// Show
    @Operation(
            summary = "Détails compétence",
            description = "Endpoint permettant de récupérer d'afficher les détails liés à une compétence.")
    @GetMapping("competences/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        CompetencesModel competence = (CompetencesModel) this.competencesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élélement n'existe pas :: " + ref));
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, competence);
    }

    /// Store
    @Operation(
            summary = "Enregistrement d'une nouvelle compétence",
            description = "Endpoint permettant d'enregistrer une nouvelle compétence.")
    @PostMapping("competences/store")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> store(@Valid @RequestBody List<CompetencesDTO> dataList) throws ResourceNotFoundException {
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findById(1L).orElseThrow(() -> new ResourceNotFoundException("Élément non trouvé pour cet identifiant :: 1" ));

        /// - Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

        /// - Initialiser une liste pour enregistrer plusieurs compétences et une liste pour les compétences existantes
        List<CompetencesModel> savedCompetences = new ArrayList<>();
        List<String> alreadyExists = new ArrayList<>();

        /// - Initialiser la boucle pour enregistrer plusieurs compétences
        for (CompetencesDTO dto : dataList) {
            CompetencesModel checkData = this.competencesRepository.findFisrtByLibelleCompetence(dto.getLibelleCompetence());

            if (Objects.isNull(checkData)) {
                CompetencesModel competences = new CompetencesModel();
                competences.setLibelleCompetence(dto.getLibelleCompetence());
                competences.setNiveauCompetence(dto.getNiveauCompetence());
                competences.setStatuts(statut);
                competences.setCreatedBy(get_user);
                competences.setUpdatedBy(get_user);
                savedCompetences.add(this.competencesRepository.save(competences));
            } else {
                alreadyExists.add(dto.getLibelleCompetence());
            }
        }

        /// - Formater le return
        if (!alreadyExists.isEmpty()) {
            return ResponseHandler.generateResponse("Certaines compétences existent déjà",
                    HttpStatus.ALREADY_REPORTED,
                    Map.of("enregsitrées", savedCompetences, "existantes", alreadyExists)
            );
        }
        return ResponseHandler.generateResponse("Enregistrement effectué avec succès", HttpStatus.OK, savedCompetences);
    }

    /// Update
    @Operation(
            summary = "Modification d'une compétence",
            description = "Endpoint permettant de modifier une compétence.")
    @PutMapping("competences/update")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> update(@Valid @RequestBody CompetencesDTO data) throws ResourceNotFoundException{
        /// Vérifier si la donnée existe déjà
        StatutsModel statut = this.statutsRepository.findByLibelleStatutIgnoreCase("ACTIF").orElseThrow(() -> new ResourceNotFoundException("Le statut existe pas :: ACTIF"));

        CompetencesModel competence = (CompetencesModel) this.competencesRepository.findByRef(data.getRef()).orElse(null);

        if (competence == null) {
            return ResponseHandler.generateResponse("Attention la ref de l'élément n'existe pas : " +data.getRef(), HttpStatus.NOT_FOUND, null);
        }

        /// - Vérifier si les nouvelles valeurs ne sont pas déjà utilisées par un autre enregistrement
        CompetencesModel checkData = this.competencesRepository.findFisrtByLibelleCompetenceAndIdNot(data.getLibelleCompetence(), data.getId());
        if (checkData != null) {
            return ResponseHandler.generateResponse("Les nouvelles valeurs sont déjà utilisées par un autre enregistrement.", HttpStatus.CONFLICT, checkData);
        }

        /// - Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UsersModel get_user = (UsersModel) this.usersRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé :: " + username));

        /// - Mettre à jour les champs de l'instance existante avec les nouvelles valeurs
        competence.setLibelleCompetence(data.getLibelleCompetence());
        competence.setNiveauCompetence(data.getNiveauCompetence());
        competence.setStatuts(statut);
        competence.setUpdatedBy(get_user);
        this.competencesRepository.save(competence);

        return ResponseHandler.generateResponse("Modification effectuée avec succès", HttpStatus.OK, competence);
    }

    /// Delete
    @Operation(
            summary = "Supression  d'une compétence",
            description = "Endpoint permettant de supprimer une compétence.")
    @DeleteMapping("competences/{ref}/delete")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> destroy(@PathVariable(value = "ref") String ref) throws ResourceNotFoundException{
        CompetencesModel competence = (CompetencesModel) this.competencesRepository.findByRef(ref).orElseThrow(() -> new ResourceNotFoundException("La référence de l'élément n'existe pas :: " + ref));

        this.competencesRepository.delete(competence);

        return ResponseHandler.generateResponse("Suppression effectuée avec succès !", HttpStatus.OK, competence);
    }
}
