package com.gestion.admin_portfolio.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignupRequest {

    @Size(min = 3, max = 255)
    private String nom;

    @Size(min = 3, max = 255)
    private String prenoms;

    @Size(min = 3, max = 255)
    private String email;

    @Size(min = 3, max = 255)
    private String telephone;

    @NotBlank
    @Size(min = 3)
    private String password;

}
