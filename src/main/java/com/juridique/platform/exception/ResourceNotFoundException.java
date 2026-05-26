package com.juridique.platform.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception personnalisée levée lorsqu'une ressource n'est pas trouvée.
 * L'annotation @ResponseStatus indique à Spring de retourner un code 
 * de statut 404 NOT FOUND lorsque cette exception est levée.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
