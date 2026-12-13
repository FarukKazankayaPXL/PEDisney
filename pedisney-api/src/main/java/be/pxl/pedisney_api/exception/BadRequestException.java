package be.pxl.pedisney_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Error caused by invalid input from the user. {@code @ResponseStatus} makes Spring automatically
 * return status 400 Bad Request for it, with the message in the response. A {@link RuntimeException} does
 * not have to be declared everywhere with {@code throws}.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    /**
     * @param message explanation of what is wrong with the input
     */
    public BadRequestException(String message) {
        super(message);
    }
}
