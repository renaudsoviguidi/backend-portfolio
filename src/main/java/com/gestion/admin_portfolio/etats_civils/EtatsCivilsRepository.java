package com.gestion.admin_portfolio.etats_civils;

import com.gestion.admin_portfolio.roles.RolesModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EtatsCivilsRepository extends JpaRepository<EtatsCivilsModel, Long> {

    Optional<Object> findByRef(String ref);

    EtatsCivilsModel findFisrtByLibelleEtatCivil(String libelleEtatCivil);

    EtatsCivilsModel findFisrtByLibelleEtatCivilAndIdNot(String libelleEtatCivil, Long id);
}
