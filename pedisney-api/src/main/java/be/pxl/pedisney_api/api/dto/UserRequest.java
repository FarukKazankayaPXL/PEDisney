package be.pxl.pedisney_api.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * The JSON body of {@code POST /users}. {@code @Valid} in the controller checks the annotations;
 * on an error a 400 follows with the messages.
 *
 * @param username the username (required)
 * @param email a valid email address (required), this becomes the login
 * @param password the password in plain text (required); it is stored encrypted
 */
public record UserRequest(
        @NotBlank(message = "username must not be blank")
        String username,
        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        String email,
        @NotBlank(message = "password must not be blank")
        String password) {
}
