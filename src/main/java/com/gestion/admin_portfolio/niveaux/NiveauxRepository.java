package com.gestion.admin_portfolio.niveaux;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NiveauxRepository extends JpaRepository<NiveauxModel, Long> {
    Optional<Object> findByRef(String ref);

    NiveauxModel findFisrtByLibelleNiveau(String descriptionNiveau);

    NiveauxModel findFisrtByLibelleNiveauAndIdNot(String libelleNiveau, Long id);
}
