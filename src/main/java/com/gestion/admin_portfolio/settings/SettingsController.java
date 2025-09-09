package com.gestion.admin_portfolio.settings;

import com.gestion.admin_portfolio.competences.CompetencesRepository;
import com.gestion.admin_portfolio.etats_civils.EtatsCivilsRepository;
import com.gestion.admin_portfolio.langues.LanguesRepository;
import com.gestion.admin_portfolio.niveaux.NiveauxRepository;
import com.gestion.admin_portfolio.reseaux_sociaux.ReseauxSociauxRepository;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import com.gestion.admin_portfolio.roles.RolesRepository;
import com.gestion.admin_portfolio.statuts.StatutsRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Paramètres", description = "Gestion des paramètres management APIs") /// - Nom du module sur swagger
@RequestMapping("api/")
public class SettingsController {

    @Autowired
    RolesRepository rolesRepository;

    @Autowired
    StatutsRepository statutsRepository;

    @Autowired
    EtatsCivilsRepository etatsCivilsRepository;

    @Autowired
    ReseauxSociauxRepository reseauxSociauxRepository;

    @Autowired
    CompetencesRepository competencesRepository;

    @Autowired
    NiveauxRepository niveauxRepository;

    @Autowired
    LanguesRepository languesRepository;

    /// Paramètres
    @Operation(
            summary = "Paramètrage de l'administration",
            description = "Endpoint permettant de paramètrer l'administration.") /// - Description de l'endpoint
    @GetMapping("admin/settings")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> AllSettings() {

        try {
            long rolesCount = rolesRepository.count();
            long statutsCount = statutsRepository.count();
            long etatsCivilsCount = etatsCivilsRepository.count();
            long reseauxSociauxCount = reseauxSociauxRepository.count();
            long competencesCount = competencesRepository.count();
            long niveauxCount = niveauxRepository.count();
            long languesCount = languesRepository.count();

            /// - Création d'une map pour stocker les résultats
            Map<String, Object> response = new HashMap<>();
            response.put("roles", rolesCount);
            response.put("statuts", statutsCount);
            response.put("etats_civils", etatsCivilsCount);
            response.put("reseaux_sociaux", reseauxSociauxCount);
            response.put("competences", competencesCount);
            response.put("niveaux", niveauxCount);
            response.put("langues", languesCount);

            return ResponseHandler.generateResponse("Succès", HttpStatus.OK, response);
        } catch (Exception e) {
            return  ResponseHandler.generateResponse("Erreur lors de la récupération des paramètres.", HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
