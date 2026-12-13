package be.pxl.pedisney_api.api.dto;

import java.time.LocalDateTime;

import be.pxl.pedisney_api.domain.Appearance;

/**
 * Short view of a single appearance within the list per figure ({@code GET /disney/appearance}).
 * The name of the figure is missing here, it is already in {@link FigureAppearancesDTO}.
 *
 * @param appearanceId the id of the appearance
 * @param latitude the latitude as text
 * @param longitude the longitude as text
 * @param dateTime when the figure was spotted
 * @param notes the notes
 */
public record AppearanceSummaryDTO(
        Long appearanceId,
        String latitude,
        String longitude,
        LocalDateTime dateTime,
        String notes) {

    /**
     * Converts an entity to this DTO, so the entity itself never leaks out of the service layer.
     * Used as a method reference: {@code AppearanceSummaryDTO::new}.
     *
     * @param appearance the entity the data is copied from
     */
    public AppearanceSummaryDTO(Appearance appearance) {
        this(appearance.getId(), appearance.getLatitude(), appearance.getLongitude(),
                appearance.getDateTime(), appearance.getNotes());
    }
}
