package com.gestion.admin_portfolio.users;

import com.gestion.admin_portfolio.roles.RolesDTO;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class UserWithRolesDTO {
    private Long id;
    private String ref;
    private String username;
    private String email;
    private String nom;
    private String prenoms;
    private String telephone;
    private Boolean is_active;
    private Date createdAt;
    private UsersModel createdBy;
    private Date updatedAt;
    private UsersModel updatedBy;
    private List<RolesDTO> roles;


}
