package com.gestion.admin_portfolio.rolesusers;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.admin_portfolio.roles.RolesModel;
import com.gestion.admin_portfolio.users.UsersModel;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Data
@Entity
@Table(name = RolesUsersModel.TABLE_NAME)
public class RolesUsersModel {
    /// - Table name
    public static final  String TABLE_NAME = "rolesusers";
    /// - Liste des attributs
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    @OnDelete(action = OnDeleteAction.CASCADE)
    private com.gestion.admin_portfolio.users.UsersModel user;

    @Transient
    private Long idUser;

    @ManyToOne
    @JoinColumn(name = "role_id")
    @JsonManagedReference
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RolesModel role;

    @Transient
    private Long idRole;

    public RolesUsersModel() {

    }
}
