package com.gestion.admin_portfolio.statuts;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StatutsRepository extends JpaRepository<StatutsModel, Long> {

    StatutsModel findFirstByLibelleStatut(String libelleStatut);

    StatutsModel findFirstByLibelleStatutAndIdNot(String libelleStatut, Long id);

    Optional<Object> findByLibelleStatut(String libelleStatutActif);

    Optional<Object> findByRef(String ref);

    Optional<StatutsModel> findByLibelleStatutIgnoreCase(String libelleStatut);
}
