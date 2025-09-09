package com.gestion.admin_portfolio.rolesusers;

import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import com.gestion.admin_portfolio.users.UsersModel;
import com.gestion.admin_portfolio.users.UsersRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Rôle user", description = "Gestion des rôles utilisateurs APIs") /// Nom du module sur swagger
@RequestMapping("api")
public class RolesUsersController {

    @Autowired
    UsersRepository usersRepository;

    @Autowired
    RolesUsersRepository rolesUsersRepository;

    @GetMapping("role_users/{id}")
    public ResponseEntity<Object> getRolesUser(@PathVariable(value = "id")Long elementId) throws ResourceNotFoundException {
        UsersModel user = this.usersRepository.findById(elementId).orElseThrow(() -> new ResourceNotFoundException("Element not found for this id ::" +elementId));
        List<RolesUsersModel> rolesUser = this.rolesUsersRepository.findByUser(user);
        return ResponseHandler.generateResponse("success", HttpStatus.OK, rolesUser);
    }

}
