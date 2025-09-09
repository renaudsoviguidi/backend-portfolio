package com.gestion.admin_portfolio.langues;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LanguesRepository extends JpaRepository<LanguesModel, Long> {
    Optional<Object> findByRef(String ref);

    LanguesModel findFisrtByLibelleLangue(String libelleLangue);

    LanguesModel findFisrtByLibelleLangueAndIdNot(String libelleLangue, Long id);
}
