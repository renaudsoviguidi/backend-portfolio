package com.gestion.admin_portfolio.users;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class UserDetailsImpl implements UserDetails {
    private static final long serialVersionUID = 1L;

    @Getter
    private Long id;
    private String ref;
    private String username;
    @Getter
    private String nom;
    private String prenoms;
    private String email;
    @JsonIgnore
    private String password;
    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(Long id, String ref, String username, String nom, String prenoms, String email, String password, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.ref = ref;
        this.username = username;
        this.nom = nom;
        this.prenoms = prenoms;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
    }

    /// - Fonction permettant de gérer les permissions pour les routes du système
    public static UserDetailsImpl build(UsersModel user) {
        List<GrantedAuthority> authorities = user.getRolesModel().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getLibelleRole()))
                .collect(Collectors.toList());

        return new UserDetailsImpl(
                user.getId(),
                user.getRef(),
                user.getUsername(),
                user.getNom(),
                user.getPrenoms(),
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }


    /// - Appeler la variable authorities ici pour que la valeur monte sur chaque route et vérifier le rôle de l'utilisateur
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public String getPrenoms() { return prenoms; }


    public String getEmail() {
        return email;
    }

    public String getRef() { return ref; }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }
}
