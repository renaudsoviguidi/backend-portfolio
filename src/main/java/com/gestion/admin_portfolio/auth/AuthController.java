package com.gestion.admin_portfolio.auth;

import com.gestion.admin_portfolio.emails.EmailModel;
import com.gestion.admin_portfolio.emails.EmailService;
import com.gestion.admin_portfolio.emails.EmailTemplateService;
import com.gestion.admin_portfolio.exceptions.ResourceNotFoundException;
import com.gestion.admin_portfolio.responses.JwtResponse;
import com.gestion.admin_portfolio.responses.MessageResponse;
import com.gestion.admin_portfolio.responses.ResponseHandler;
import com.gestion.admin_portfolio.security.JwtUtils;
import com.gestion.admin_portfolio.users.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@Tag(name = "Authentification", description = "Gestion des inscriptions et connexions management APIs") // nom du module sur swagger
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UsersRepository usersRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    UserService userService;

    @Autowired
    private EmailService emailService;

    @Operation(
            summary = "Authentification d'un utilisateur de la plateforme",
            description = "Endpoint permettant d'authentifier un utilisateur de la plateforme.") /// - Description de l'endpoint

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);


        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        UserWithRolesDTO user = this.userService.getOneUsersWithRoles(userDetails.getRef());
        if (user.getId() == null){
            return ResponseHandler.generateResponse("L'identifiant de l'utilisateur n'existe pas : "+userDetails.getId(), HttpStatus.NOT_FOUND,null);
        }
        return ResponseEntity.ok(new JwtResponse(
                jwt,
                userDetails.getId(),
                userDetails.getRef(),
                userDetails.getUsername(),
                userDetails.getNom(),
                userDetails.getPrenoms(),
                userDetails.getEmail(),
                user
        ));

    }

    @Operation(
            summary = "Inscription d'un nouveau utilisateur de la plateforme",
            description = "Endpoint permettant d'enregistrer un nouveau utilisateur de la plateforme.") // description de l'endpoint
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest, HttpServletRequest request) throws ResourceNotFoundException {

        try {

            if (usersRepository.existsByUsername(signUpRequest.getEmail())) {
                return ResponseEntity
                        .badRequest()
                        .body(new MessageResponse("Error: Le nom d'utilisateur existe déjà."));
            } else if (usersRepository.existsByTelephone(signUpRequest.getTelephone())) {
                return  ResponseEntity.badRequest()
                        .body(new MessageResponse("Error: Le numéro de téléphone existe déjà."));
            }

            UsersModel user = new UsersModel();
            user.setUsername(signUpRequest.getEmail());
            user.setPassword(encoder.encode(signUpRequest.getPassword()));
            user.setEmail(signUpRequest.getEmail());
            user.setNom(signUpRequest.getNom());
            user.setPrenoms(signUpRequest.getPrenoms());
            user.setTelephone(signUpRequest.getTelephone());

            usersRepository.save(user);

            /// - Envoyer un email à l'utilisateur enregistré

            /// --- Récupérer les variables à mettre dans le template
            Map<String, String> variables = new HashMap<>();
            variables.put("nom", user.getNom());
            variables.put("prenoms", user.getPrenoms());
            variables.put("email", user.getEmail());

            /// - Charger le contenu du template d'e-mail
            EmailTemplateService emailTemplateService = new EmailTemplateService();
            String emailContent = emailTemplateService.loadEmailTemplate("email_new_compte", variables);

            /// - Préparer l'EmailModel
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

        } catch (Exception e) {
            // TODO: handle exception
            return ResponseHandler.generateResponse(e.getMessage(), HttpStatus.MULTI_STATUS, null);
        }

    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response) {
        response.setHeader("Authorization", "");
        return ResponseEntity.ok("Logged out successfully");
    }

}
