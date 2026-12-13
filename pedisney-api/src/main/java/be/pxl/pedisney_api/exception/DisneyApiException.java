package be.pxl.pedisney_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Error when the external Disney API is unreachable or returns an error. That is a status 502 Bad Gateway.
 */
@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class DisneyApiException extends RuntimeException {

    /**
     * @param message explanation of what went wrong
     * @param cause the original error
     */
    public DisneyApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
