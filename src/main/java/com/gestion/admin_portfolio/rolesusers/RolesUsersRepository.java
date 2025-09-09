package com.gestion.admin_portfolio.rolesusers;

import com.gestion.admin_portfolio.roles.RolesModel;
import com.gestion.admin_portfolio.users.UsersModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public interface RolesUsersRepository extends JpaRepository<RolesUsersModel, Long> {

    List<RolesUsersModel> findByUser(UsersModel user);

    boolean existsByUserAndRole(UsersModel user, RolesModel role);
}
