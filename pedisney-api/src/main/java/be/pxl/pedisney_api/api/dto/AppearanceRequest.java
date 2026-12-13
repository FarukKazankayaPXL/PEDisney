package be.pxl.pedisney_api.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The JSON body of {@code POST /disney/appearance}.
 *
 * @param figure the exact name of the Disney figure (required)
 * @param latitude the latitude as a decimal number (required); the service checks the range
 * @param longitude the longitude as a decimal number (required); the service checks the range
 * @param dateTime optional, format {@code yyyy-MM-ddTHH:mm:ss}; defaults to the current time
 * @param notes optional notes, at most 1000 characters
 */
public record AppearanceRequest(
        @NotBlank(message = "figure must not be blank")
        String figure,
        @NotBlank(message = "latitude must not be blank")
        @Pattern(regexp = "-?\\d+(\\.\\d+)?", message = "latitude must be a decimal number")
        String latitude,
        @NotBlank(message = "longitude must not be blank")
        @Pattern(regexp = "-?\\d+(\\.\\d+)?", message = "longitude must be a decimal number")
        String longitude,
        String dateTime,
        @Size(max = 1000, message = "notes may not be longer than 1000 characters")
        String notes) {
}
