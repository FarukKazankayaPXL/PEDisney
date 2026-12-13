package be.pxl.pedisney_api.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Central place for error handling of all controllers.
 *
 * <p>Custom exceptions (such as {@code BadRequestException}) set their own status code with
 * {@code @ResponseStatus}. Only the validation errors of {@code @Valid} need shared handling,
 * and that lives here.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Called when {@code @Valid} finds an error in a request body. Collects the messages of
     * all violations (e.g. "email must be a valid email address") in a list.
     *
     * @param ex the exception with all validation errors
     * @return the list of error messages, with status 400 Bad Request
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = new ArrayList<>();
        for (ObjectError error : ex.getBindingResult().getAllErrors()) {
            errors.add(error.getDefaultMessage());
        }
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
}
