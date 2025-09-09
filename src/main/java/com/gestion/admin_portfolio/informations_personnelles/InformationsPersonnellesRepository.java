package com.gestion.admin_portfolio.informations_personnelles;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.UniqueElements;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InformationsPersonnellesRepository extends JpaRepository<InformationsPersonnellesModel, Long> {
    Optional<Object> findByRef(String ref);

    InformationsPersonnellesModel findFisrtByEmailInformation(String emailInformation);

    InformationsPersonnellesModel findFisrtByEmailInformationAndIdNot(String emailInformation, Long id);

    InformationsPersonnellesModel findFirstByOrderByIdAsc();
}
