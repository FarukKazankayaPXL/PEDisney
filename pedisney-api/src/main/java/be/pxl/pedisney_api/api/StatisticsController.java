package be.pxl.pedisney_api.api;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import be.pxl.pedisney_api.api.dto.UserStatsDTO;
import be.pxl.pedisney_api.service.StatisticsService;

/**
 * REST controller of the API layer for the statistics of the logged-in user.
 * Like the other controllers it contains no logic and delegates to the service.
 */
@RestController
@RequestMapping("/users/stats")
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * Constructor injection
     *
     * @param statisticsService the service that calculates the statistics
     */
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * {@code GET /users/stats}: returns the statistics of the logged-in user: number of spottings,
     * number of distinct figures, average time between spottings and the most found figure.
     *
     * @param authentication the logged-in user; only their own appearances count
     * @return the statistics as a DTO (status 200)
     */
    @GetMapping
    public UserStatsDTO getStatistics(Authentication authentication) {
        return statisticsService.getUserStatistics(authentication.getName());
    }
}
