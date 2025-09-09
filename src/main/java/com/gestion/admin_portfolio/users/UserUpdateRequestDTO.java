package com.gestion.admin_portfolio.users;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class UserUpdateRequestDTO {

    private Long id;

    private String ref;

    @Size(min = 3, max = 255)
    private String nom;

    @Size(min = 3, max = 255)
    private String prenoms;

    @Size(min = 3, max = 255)
    private String telephone;

    @Size(min = 3, max = 255)
    private String email;

    private Set<Long> roleIds;

}
