package com.gestion.admin_portfolio.users;

import com.gestion.admin_portfolio.roles.RolesDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    UsersRepository usersRepository;

    public Page<UserWithRolesDTO> getUsersWithRoles(Pageable pageable) {
        /// - Récupérer d'abord la liste des utilisateurs avec le model principale
        Page<UsersModel> usersWithRoles = usersRepository.findAllWithRoles(pageable);

        /// Créer une liste de DTO pour stocker les utilisateurs avec leurs rôles
        List<UserWithRolesDTO> usersWithRolesDTO = new ArrayList<>();

        for (UsersModel user : usersWithRoles) {
            UserWithRolesDTO dto = new UserWithRolesDTO();
            /// - Copier les propriétés de l'utilisateur dont nous avons besoin vers le DTO
            dto.setId(user.getId());
            dto.setEmail(user.getEmail());
            dto.setUsername(user.getUsername());
            dto.setNom(user.getNom());
            dto.setPrenoms(user.getPrenoms());
            dto.setTelephone(user.getTelephone());
            dto.setCreatedAt(user.getCreatedAt());
            dto.setUpdatedAt(user.getUpdatedAt());
            dto.setCreatedBy(user.getCreatedBy());
            dto.setUpdatedBy(user.getUpdatedBy());
            dto.setIs_active(user.getIs_active());

            /// - Copier les rôles en utilisant un autre DTO
            List<RolesDTO> roleDTOs = user.getRoles().stream()
                    .map(role -> {
                        RolesDTO roleDTO = new RolesDTO();
                        roleDTO.setId(role.getRole().getId());
                        roleDTO.setLibelleRole(role.getRole().getLibelleRole());
                        roleDTO.setDescriptionRole(role.getRole().getDescriptionRole());
                        roleDTO.setStatutId(role.getRole().getStatuts().getId());
                        return roleDTO;
                    })
                    .collect(Collectors.toList());
            dto.setRoles(roleDTOs);

            usersWithRolesDTO.add(dto);
        }

        /// - Créer un objet Page à partir de la liste paginée des DTO
        return new PageImpl<>(usersWithRolesDTO, pageable, usersWithRoles.getTotalElements());
    }


    /// Récupérer les infos d'un utilisateur
    public UserWithRolesDTO getOneUsersWithRoles(String ref) {

        /// Récupérer d'abord la liste des utilisateurs avec le model principale
        Optional<UsersModel> optionalUser = usersRepository.findUserWithRolesByRef(ref);
        UsersModel user = optionalUser.orElse(null);

        UserWithRolesDTO userWithRolesDTO = new UserWithRolesDTO();

        if(user != null){

            /// - Copier les propriétés de l'utilisateur dont nous avons besoin vers le DTO
            userWithRolesDTO.setId(user.getId());
            userWithRolesDTO.setRef(user.getRef());
            userWithRolesDTO.setEmail(user.getEmail());
            userWithRolesDTO.setUsername(user.getUsername());
            userWithRolesDTO.setNom(user.getNom());
            userWithRolesDTO.setPrenoms(user.getPrenoms());
            userWithRolesDTO.setTelephone(user.getTelephone());
            userWithRolesDTO.setCreatedAt(user.getCreatedAt());
            userWithRolesDTO.setUpdatedAt(user.getUpdatedAt());
            userWithRolesDTO.setCreatedBy(user.getCreatedBy());
            userWithRolesDTO.setUpdatedBy(user.getUpdatedBy());
            userWithRolesDTO.setIs_active(user.getIs_active());

            /// - Copier les rôles en utilisant un autre DTO
            List<RolesDTO> roleDTOs = user.getRoles().stream()
                    .map(
                            role -> {
                                RolesDTO roleDTO = new RolesDTO();
                                roleDTO.setId(role.getRole().getId());
                                roleDTO.setLibelleRole(role.getRole().getLibelleRole());
                                roleDTO.setDescriptionRole(role.getRole().getDescriptionRole());
                                roleDTO.setStatutId(role.getRole().getStatuts().getId());
                                return roleDTO;
                            }
                    )
                    .collect(Collectors.toList());
            userWithRolesDTO.setRoles(roleDTOs);

        }

        return userWithRolesDTO;

    }
}
