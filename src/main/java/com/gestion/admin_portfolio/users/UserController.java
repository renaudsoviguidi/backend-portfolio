package com.gestion.admin_portfolio.users;

import com.gestion.admin_portfolio.emails.EmailModel;
import com.gestion.admin_portfolio.emails.EmailService;
import com.gestion.admin_portfolio.emails.EmailTemplateService;
import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.responses.MessageResponse;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import com.gestion.admin_portfolio.roles.RolesModel;
import com.gestion.admin_portfolio.roles.RolesRepository;
import com.gestion.admin_portfolio.rolesusers.RolesUsersModel;
import com.gestion.admin_portfolio.rolesusers.RolesUsersRepository;
import com.gestion.admin_portfolio.security.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs APIs") // nom du module sur swagger
@RequestMapping("api/")
public class UserController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UsersRepository usersRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    RolesRepository rolesRepository;

    @Autowired
    RolesUsersRepository rolesUsersRepository;

    @Autowired
    UserService userService;

    @Autowired
    private EmailService emailService;

    @Operation(
            summary = "Liste des utilisateurs",
            description = "Endpoint permettant de récupérer la liste des utilisateurs.") /// - Description de l'endpoint
    @GetMapping("users")
    public ResponseEntity<Object> index(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {

        /// - Créer un objet PageRequest pour la pagination
        PageRequest pageable = PageRequest.of(page, size, Sort.Direction.DESC, "id");

        /// - Utiliser le service pour obtenir une page d'utilisateurs avec leurs rôles
        Page<UserWithRolesDTO> usersPage = userService.getUsersWithRoles(pageable);

        /// - Obtener la liste des utilisateurs de la page actuelle
        List<UserWithRolesDTO> users = usersPage.getContent();

        long totalElements = usersPage.getTotalElements();
        int totalPages = usersPage.getTotalPages();

        Map<String, Object> response = new HashMap<>();
        response.put("users", users);
        response.put("totalElements", totalElements);
        response.put("totalPages", totalPages);
        response.put("currentPage", page);

        return ResponseHandler.generateResponse("success", HttpStatus.OK, response);
    }



    @Operation(
            summary = "Détails user",
            description = "Endpoint permettant d'afficher les détails liés à un utilisateur.")
    @GetMapping("users/{ref}/show")
    public ResponseEntity<Object> show(@PathVariable(value = "ref")String ref) throws ResourceNotFoundException {
        UserWithRolesDTO user = this.userService.getOneUsersWithRoles(ref);
    if (user.getId() == null){
        return ResponseHandler.generateResponse("La référence de l'utilisateur n'existe pas : " + ref, HttpStatus.NOT_FOUND,null);
    }
        return ResponseHandler.generateResponse("Succès", HttpStatus.OK,user);
    }

    @PostMapping("users/inscription")
    public ResponseEntity<Object> store(@Valid @RequestBody UserDTO data) throws ResourceNotFoundException {
        /// - Enregistrement de l'utilisateur
        try {

            if (usersRepository.existsByUsername(data.getEmail())) {
                return ResponseEntity
                        .badRequest()
                        .body(new MessageResponse("Error: Le nom d'utilisateur existe déjà."));
            } else if (usersRepository.existsByTelephone(data.getTelephone())) {
                return  ResponseEntity.badRequest()
                        .body(new MessageResponse("Error: Le numéro de téléphone existe déjà."));
            }

            UsersModel user = new UsersModel();
            user.setUsername(data.getEmail());
            user.setPassword(encoder.encode(data.getPassword()));
            user.setEmail(data.getEmail());
            user.setNom(data.getNom());
            user.setPrenoms(data.getPrenoms());
            user.setTelephone(data.getTelephone());
            usersRepository.save(user);

            /// - Enregistrer les roles de l'utilisateur
            Set<Long> listeRoles = data.getRoleIds();

            for (Long roleId: listeRoles){
                /// - Vérifier si le role existe
                RolesModel role = this.rolesRepository.findById(roleId).orElseThrow(() -> new ResourceNotFoundException("Element not found for this id ::" +roleId));

                RolesUsersModel r = new RolesUsersModel();
                r.setUser(user);
                r.setRole(role);
                this.rolesUsersRepository.save(r);
            }


            /// --- Envoyer un email à l'utilisateur enregistré

            /// --- Récupérer les variables à mettre dans le template
            Map<String, String> variables = new HashMap<>();
            variables.put("nom", user.getNom());
            variables.put("prenoms", user.getPrenoms());
            variables.put("email", user.getEmail());

            /// --- Charger le contenu du template d'e-mail
            EmailTemplateService emailTemplateService = new EmailTemplateService();
            String emailContent = emailTemplateService.loadEmailTemplate("email_new_compte", variables);

            /// --- Préparer l'EmailModel
            EmailModel emailDetails = new EmailModel();
            emailDetails.setRecipient(user.getUsername());
            emailDetails.setSubject("Confirmation d'inscription");
            emailDetails.setMsgBody(emailContent);

            /// --- Envoyer l'e-mail de confirmation
            try {
                /// --- Envoyer l'e-mail de confirmation
                emailService.sendMailWithTemplate(emailDetails);
                return ResponseHandler.generateResponse("Enregistrement effectué avec succès. Un mail a été envoyé et contient les informations de connexion de l\\'utilisateur.", HttpStatus.OK, null);
            } catch (Exception e) {
                /// --- Afficher le message d'erreur
                String errorMessage = "Enregistrement effectué.Echec d\\'envoie des informations de connexion par mail. Bien vouloir contacter l\\'administrateur : " + e.getMessage();
                return ResponseHandler.generateResponse(errorMessage, HttpStatus.OK, null);
            }

        }catch (Exception e){
            return ResponseHandler.generateResponse(e.getMessage(), HttpStatus.MULTI_STATUS, null);
        }
    }

    @PutMapping("users/update")
    public ResponseEntity<Object> update(@Valid @RequestBody UserUpdateRequestDTO data) throws ResourceNotFoundException {

        try {
            UsersModel user = (UsersModel) this.usersRepository.findByRef(data.getRef()).orElseThrow(() -> new ResourceNotFoundException("Element not found for this ref :: " + data.getRef()));

            if (usersRepository.existsByUsernameAndIdNot(user.getUsername(),data.getId())) {
                return ResponseEntity
                        .badRequest()
                        .body(new MessageResponse("Error: Le nom d'utilisateur existe déjà."));
            }

            user.setEmail(data.getEmail());
            user.setUsername(data.getEmail());
            user.setNom(data.getNom());
            user.setPrenoms(data.getPrenoms());
            user.setTelephone(data.getTelephone());
            usersRepository.save(user);

            /// - Set user role
            /// 1- Delete all role for current user
            List<RolesUsersModel> rolesUser = this.rolesUsersRepository.findByUser(user);
            this.rolesUsersRepository.deleteAll(rolesUser);

            /// 2- Set new roles
            Set<Long> listeRoles = data.getRoleIds();
            for (Long roleId: listeRoles){
                /// - Vérifier si le role existe

                RolesModel role = this.rolesRepository.findById(roleId).orElseThrow(() -> new ResourceNotFoundException("Element not found for this id ::" +roleId));
                RolesUsersModel r = new RolesUsersModel();
                r.setUser(user);
                r.setRole(role);
                this.rolesUsersRepository.save(r);
            }

            return ResponseEntity.ok(new MessageResponse("Modification effectuée avec succès."));

        } catch (Exception e) {
            // TODO: handle exception
            return ResponseHandler.generateResponse(e.getMessage(), HttpStatus.MULTI_STATUS, null);
        }
    }

    @DeleteMapping("users/{ref}/delete")
    public ResponseEntity<Object> deleteElement(@PathVariable(value = "ref") String ref)
            throws ResourceNotFoundException {
        UsersModel user = (UsersModel) usersRepository.findByRef(ref)
                .orElseThrow(() -> new ResourceNotFoundException("Element not found for this ref :: " + ref));

        try{
            /// - Delete all role for user
            List<RolesUsersModel>   rolesUser = this.rolesUsersRepository.findByUser(user);
           this.rolesUsersRepository.deleteAll(rolesUser);

           this.usersRepository.delete(user);

            return ResponseHandler.generateResponse("Deleted!", HttpStatus.OK, "");
        }catch (Exception e){
            return ResponseHandler.generateResponse("Vous ne pouvez pas supprimer cet utilisateur!", HttpStatus.CONFLICT, user);
        }

    }



}
