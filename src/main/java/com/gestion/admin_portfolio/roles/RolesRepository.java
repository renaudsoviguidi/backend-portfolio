package com.gestion.admin_portfolio.roles;

import com.gestion.admin_portfolio.statuts.StatutsModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolesRepository extends JpaRepository<RolesModel, Long> {
    RolesModel findFisrtByLibelleRole(String libelleRole);
    RolesModel findFisrtByLibelleRoleAndIdNot(String libelleRole, Long id);

    Optional<Object> findByLibelleRole(String libelleRole);

    Optional<Object> findByRef(String ref);
}
