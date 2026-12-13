package be.pxl.pedisney_api.api.dto;

/**
 * Response for {@code GET /users/stats}. The name {@code mostFoundFgures} contains the typo from the assignment,
 * because the JSON key must be named exactly like that.
 *
 * @param totalDisneyFiguresSpotted the total number of appearances of the user
 * @param uniqueSpottings the number of distinct figures
 * @param averageTimeBetweenSpottings average time between spottings as text, {@code null} with fewer than 2
 * @param mostFoundFgures the most found figure, {@code null} without appearances
 */
public record UserStatsDTO(
        long totalDisneyFiguresSpotted,
        long uniqueSpottings,
        String averageTimeBetweenSpottings,
        MostFoundFigureDTO mostFoundFgures) {
}
