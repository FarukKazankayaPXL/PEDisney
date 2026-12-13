package be.pxl.pedisney_api.api.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response for {@code POST /disney/appearance}: the saved appearance with extra data from the Disney API.
 *
 * @param figure the name of the Disney figure, as the Disney API returns it
 * @param appearanceId the id of the new appearance in our database
 * @param disneyId the id of the figure at Disney
 * @param parkAttractions the attractions of the figure (from the Disney API)
 * @param latitude the latitude as text
 * @param longitude the longitude as text
 * @param dateTime when the figure was spotted
 * @param notes free-form notes, empty if there are none
 */
public record AppearanceDTO(
        String figure,
        Long appearanceId,
        Long disneyId,
        List<String> parkAttractions,
        String latitude,
        String longitude,
        LocalDateTime dateTime,
        String notes) {
}
