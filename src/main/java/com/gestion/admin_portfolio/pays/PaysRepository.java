package com.gestion.admin_portfolio.pays;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PaysRepository extends JpaRepository<PaysModel, Long> {

    @Query("SELECT new com.gestion.admin_portfolio.pays.PaysDTO(co.id, co.nompaysPays, co.nationalitePays) FROM PaysModel co ORDER BY co.nompaysPays ASC")
    List<PaysDTO> findAllIdAndNompaysAsc();

    List<QueryPaysDTO> findAllQueryPaysDTOBy();
}
