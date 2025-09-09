package com.gestion.admin_portfolio.languesniveaux;

import com.gestion.admin_portfolio.langues.LanguesModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LanguesNiveauxRepository extends JpaRepository<LanguesNiveauxModel, Long> {
    LanguesNiveauxModel findByLangues(LanguesModel langues);
}
