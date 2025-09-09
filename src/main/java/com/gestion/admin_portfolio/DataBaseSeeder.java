package com.gestion.admin_portfolio;

import com.gestion.admin_portfolio.roles.RolesModel;
import com.gestion.admin_portfolio.roles.RolesRepository;
import com.gestion.admin_portfolio.rolesusers.RolesUsersModel;
import com.gestion.admin_portfolio.rolesusers.RolesUsersRepository;
import com.gestion.admin_portfolio.statuts.StatutsModel;
import com.gestion.admin_portfolio.statuts.StatutsRepository;
import com.gestion.admin_portfolio.users.UsersModel;
import com.gestion.admin_portfolio.users.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataBaseSeeder implements CommandLineRunner {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private StatutsRepository statutsRepository;

    @Autowired
    RolesRepository rolesRepository;

    @Autowired
    RolesUsersRepository rolesUsersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
        seedStatuts();
        seedRoles();
        seedRolesUsers();
    }

    private void seedUsers() {
        String username = "renaudsoviguidi@gmail.com";
        if (usersRepository.findByUsername(username).isEmpty()) {
            UsersModel users = new UsersModel();
            users.setNom("SOVI-GUIDI");
            users.setPrenoms("Renaud");
            users.setTelephone("+229 01 66 31 62 85");
            users.setEmail(username);
            users.setUsername(username);
            users.setPassword(passwordEncoder.encode("Ren@ud701"));
            this.usersRepository.save(users);
        }

    }

    private void seedStatuts() {
        String libelleStatutActif = "ACTIF";
        if (statutsRepository.findByLibelleStatut(libelleStatutActif).isEmpty()) {
            /// - Créer et enregistrer le statut
            StatutsModel statutActif = new StatutsModel();
            statutActif.setLibelleStatut("ACTIF");
            statutActif.setDescriptionStatut("Statut actif");
            this.statutsRepository.save(statutActif);
        }

        String libelleStatutInactif = "INACTIF";
        if (statutsRepository.findByLibelleStatut(libelleStatutInactif).isEmpty()) {
            StatutsModel statutInactif = new StatutsModel();
            statutInactif.setLibelleStatut("INACTIF");
            statutInactif.setDescriptionStatut("Statut inactif");
            this.statutsRepository.save(statutInactif);
        }
    }

    private void seedRoles() {
        String libelleRole = "SUPERADMIN";
        if (rolesRepository.findByLibelleRole(libelleRole).isEmpty()) {

            RolesModel roles = new RolesModel();
            roles.setLibelleRole(libelleRole);
            roles.setDescriptionRole("RAS");
            Optional<StatutsModel> defaultStatut = statutsRepository.findById(1L);
            defaultStatut.ifPresent(roles::setStatuts);
            this.rolesRepository.save(roles);
            /*if (defaultStatut.isPresent()) {
                roles.setStatuts(defaultStatut.get());
            }*/
        }

        /// - Vérifiez si le rôle "USER" existe déjà
        String libelleRoleGestionnaire = "USER";
        if (rolesRepository.findByLibelleRole(libelleRoleGestionnaire).isEmpty()) {
            RolesModel gestionnaireRole = new RolesModel();
            gestionnaireRole.setLibelleRole(libelleRoleGestionnaire);
            gestionnaireRole.setDescriptionRole("Rôle de gestionnaire");
            Optional<StatutsModel> defaultStatut = statutsRepository.findById(1L);
            defaultStatut.ifPresent(gestionnaireRole::setStatuts);
            this.rolesRepository.save(gestionnaireRole);
        }
    }

    private void seedRolesUsers() {
        Optional<Object> userOpt = usersRepository.findByUsername("renaudsoviguidi@gmail.com");
        Optional<Object> adminRoleOpt = rolesRepository.findByLibelleRole("SUPERADMIN");
        if (userOpt.isPresent() && adminRoleOpt.isPresent()) {
            Object user = userOpt.get();
            Object adminRole = adminRoleOpt.get();

            boolean exists = rolesUsersRepository.existsByUserAndRole((UsersModel) user, (RolesModel) adminRole);
            if (!exists) {
                /// - Créer la nouvelle association
                RolesUsersModel rolesUser = new RolesUsersModel();
                rolesUser.setUser((UsersModel) user);
                rolesUser.setRole((RolesModel) adminRole);
                rolesUsersRepository.save(rolesUser);
            }
        }else {
            System.out.println("Utilisateur ou rôle non trouvé");
        }
    }

}
