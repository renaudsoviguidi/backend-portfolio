package com.gestion.admin_portfolio;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.gestion.admin_portfolio")
public class AdminPortfolioApplication {

	public static void main(String[] args) {
		SpringApplication.run(AdminPortfolioApplication.class, args);
	}

	/// - Grouper les routes pour la documentation Swagger
	@Bean
	GroupedOpenApi gestionUtilisateur() {
		return GroupedOpenApi.builder().group("Module Utilisateur")
				.pathsToMatch("/**/users/**"
						,"/**/auth/login/**"
						,"/**/auth/inscription/**"
						,"/**/rolesusers/**"
						,"/**/role_users/**"
				).build();
	}

	@Bean
	GroupedOpenApi gestionParametres() {
		return GroupedOpenApi.builder().group("Module Paramètres")
				.pathsToMatch("/**/etats-civils/**"
						,"/**/reseaux-sociaux/**"
						,"/**/competences/**"
						,"/**/niveaux/**"
						,"/**/langues/**"
				).build();
	}

	@Bean
	GroupedOpenApi gestionInformationsPersonnselles() {
		return GroupedOpenApi.builder().group("Module Informations personnelles")
				.pathsToMatch("/**/infos-personnelles/**"
				).build();
	}

}
