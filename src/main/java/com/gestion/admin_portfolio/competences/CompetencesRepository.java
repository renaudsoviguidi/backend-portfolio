package com.gestion.admin_portfolio.competences;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompetencesRepository extends JpaRepository<CompetencesModel, Long> {
    Optional<Object> findByRef(String ref);

    CompetencesModel findFisrtByLibelleCompetence(String libelleCompetence);

    CompetencesModel findFisrtByLibelleCompetenceAndIdNot(String libelleCompetence, Long id);
}
