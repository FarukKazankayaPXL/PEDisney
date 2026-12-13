package be.pxl.pedisney_api.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * The JSON body of {@code PUT /users/{userId}}.
 *
 * @param email the new email address, or {@code null} to leave it unchanged
 * @param password the new password in plain text, or {@code null} to leave it unchanged
 */
public record UserUpdateRequest(
        @Size(min = 1, message = "email must not be empty")
        @Email(message = "email must be a valid email address")
        String email,
        @Size(min = 1, message = "password must not be empty")
        String password) {
}
