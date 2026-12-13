package be.pxl.pedisney_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Error when something does not exist, e.g. an appearance with an unknown id. Returns status 404 Not Found.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * @param resource what was searched for, e.g. "Appearance"
     * @param field the field that was searched on, e.g. "id"
     * @param value the searched value as text
     */
    public ResourceNotFoundException(String resource, String field, String value) {
        super("Not found: " + resource + " with " + field + "=" + value);
    }

    /**
     * Variant for numeric values, such as an id. Converts the value to text and uses the other constructor.
     *
     * @param resource what was searched for, e.g. "Appearance"
     * @param field the field that was searched on, e.g. "id"
     * @param value the searched value
     */
    public ResourceNotFoundException(String resource, String field, long value) {
        this(resource, field, Long.toString(value));
    }
}
