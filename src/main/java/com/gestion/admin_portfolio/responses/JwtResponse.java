package com.gestion.admin_portfolio.responses;


import com.gestion.admin_portfolio.users.UserWithRolesDTO;

public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String ref;
    private String username;
    private String nom;
    private String prenoms;
    private String email;

    private UserWithRolesDTO userDTO;


    public JwtResponse(String accessToken, Long id, String ref, String username, String nom, String prenoms, String email, UserWithRolesDTO user) {
        this.token = accessToken;
        this.id = id;
        this.ref = ref;
        this.username = username;
        this.nom = nom;
        this.prenoms = prenoms;
        this.email = email;
        this.userDTO = user;
    }

    public String getAccessToken() {
        return token;
    }

    public void setAccessToken(String accessToken) {
        this.token = accessToken;
    }

    public String getTokenType() {
        return type;
    }

    public void setTokenType(String tokenType) {
        this.type = tokenType;
    }

    public String getUsername() {return username;}

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNom() {return nom;}

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenoms() {return prenoms;}

    public void setPrenoms(String prenoms) {
        this.prenoms = prenoms;
    }

    public String getEmail() {return email;}

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }
    public String getRef() {return ref;}

    public UserWithRolesDTO getUserDTO() {
        return userDTO;
    }

    public void setUserDTO(UserWithRolesDTO userDTO) {
        this.userDTO = userDTO;
    }

    @Override
    public String toString() {
        return "JwtResponse{" +
                "token='" + token + '\'' +
                ", type='" + type + '\'' +
                ", id=" + id +
                ", ref=" + ref +
                ", username='" + username + '\'' +
                ", userDTO=" + userDTO +
                '}';
    }
}
