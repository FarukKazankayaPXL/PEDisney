package be.pxl.pedisney_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Error when a logged-in user tries to do something that is not allowed, e.g. deleting someone else's
 * appearance. Returns status 403 Forbidden. 
 * 
 * 401 means "not logged in"
 * 403 means "logged in but not allowed"
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class ForbiddenActionException extends RuntimeException {

    /**
     * @param message explanation of what is not allowed
     */
    public ForbiddenActionException(String message) {
        super(message);
    }
}
