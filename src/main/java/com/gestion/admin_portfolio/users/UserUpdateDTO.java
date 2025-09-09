package com.gestion.admin_portfolio.users;

import com.gestion.admin_portfolio.rolesusers.RolesUsersModel;
import lombok.Data;

import java.util.List;


@Data
public class UserUpdateDTO {
    private UsersModel user;
    private List<RolesUsersModel> listRoles;
}
