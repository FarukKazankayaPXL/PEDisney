package be.pxl.pedisney_api.service;

import be.pxl.pedisney_api.api.dto.UserStatsDTO;

/**
 * Service layer for the statistics of a user.
 */
public interface StatisticsService {

    /**
     * Calculates the statistics based on the appearances of the logged-in user.
     *
     * @param loggedInEmail the email address of the logged-in user
     * @return number of spottings, number of unique figures, average time between spottings and most found figure
     */
    UserStatsDTO getUserStatistics(String loggedInEmail);
}
