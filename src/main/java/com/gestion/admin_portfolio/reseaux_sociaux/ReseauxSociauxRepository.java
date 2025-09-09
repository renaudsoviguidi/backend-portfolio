package com.gestion.admin_portfolio.reseaux_sociaux;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReseauxSociauxRepository extends JpaRepository<ReseauxSociauxModel, Long> {
    Optional<Object> findByRef(String ref);

    ReseauxSociauxModel findFisrtByLibelleReseau(String libelleReseau);

    ReseauxSociauxModel findFisrtByLibelleReseauAndIdNot(String libelleReseau, Long id);
}
