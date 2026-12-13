package be.pxl.pedisney_api.api.dto;

import java.time.LocalDateTime;

/**
 * The figure the user has spotted most often (part of {@link UserStatsDTO}).
 *
 * @param disneyId the id of the figure at Disney
 * @param name the name of the figure
 * @param amountOfTimesSpotted how often it was spotted
 * @param lastTimeSpotted the time of the last spotting
 */
public record MostFoundFigureDTO(
        Long disneyId,
        String name,
        long amountOfTimesSpotted,
        LocalDateTime lastTimeSpotted) {
}
