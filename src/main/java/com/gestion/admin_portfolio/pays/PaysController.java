package com.gestion.admin_portfolio.pays;

import com.gestion.admin_portfolio.informations_personnelles.InformationsPersonnellesModel;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Pays", description = "Gestion des pays management APIs") // nom du module sur swagger
@RequestMapping("api/")
public class PaysController {

    @Autowired
    PaysRepository paysRepository;

    //index
    @Operation(
            summary = "Liste des pays",
            description = "Endpoint permettant de récupérer la liste des pays.") // description de l'endpoint
    @GetMapping("pays/index")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Object> index() {
        Sort sort = Sort.by(Sort.Direction.ASC, "id");
        /// - Obtenez la liste des pays
        List<PaysModel> pays = this.paysRepository.findAll(sort);
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK, pays);
    }


    @GetMapping("pays/get_id_nompays")
    public ResponseEntity<Object> getAllPaysIdAndNompaysASC() {
        List<QueryPaysDTO> paysList = paysRepository.findAllQueryPaysDTOBy();

        return ResponseHandler.generateResponse("Success", HttpStatus.OK, paysList);
    }

    @Operation(
        summary = "Liste des pays sans la pagination",
        description = "Endpoint permettant de récupérer la liste des pays la pagination.") // description de l'endpoint
    @GetMapping("index_pays")
    public ResponseEntity<Object> index_pays() {
        Sort sort = Sort.by(Sort.Direction.ASC, "id");
        List<PaysModel> pays = this.paysRepository.findAll(sort);
        return ResponseHandler.generateResponse("success", HttpStatus.OK, pays);
    }

}
