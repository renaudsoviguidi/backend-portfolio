package com.gestion.admin_portfolio.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/// - Fonction pour les ressources non trouvées
@ResponseStatus(value= HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L ;

    public ResourceNotFoundException(String message) {
        super(message);
    }
}