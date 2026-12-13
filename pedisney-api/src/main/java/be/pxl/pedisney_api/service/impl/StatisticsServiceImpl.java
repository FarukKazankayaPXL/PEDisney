package be.pxl.pedisney_api.service.impl;

import org.springframework.stereotype.Service;

import be.pxl.pedisney_api.api.dto.UserStatsDTO;
import be.pxl.pedisney_api.repository.AppearanceRepository;
import be.pxl.pedisney_api.service.AppearanceStatistics;
import be.pxl.pedisney_api.service.StatisticsService;

/**
 * Implementation of the {@link StatisticsService}. This class only fetches the user's appearances;
 * the actual calculation happens in {@link AppearanceStatistics}, so the stream logic can be tested
 * independently of the database.
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final AppearanceRepository appearanceRepository;
    private final AppearanceStatistics appearanceStatistics;

    /**
     * Constructor injection
     *
     * @param appearanceRepository to fetch the user's appearances
     * @param appearanceStatistics does the calculations
     */
    public StatisticsServiceImpl(AppearanceRepository appearanceRepository,
                                 AppearanceStatistics appearanceStatistics) {
        this.appearanceRepository = appearanceRepository;
        this.appearanceStatistics = appearanceStatistics;
    }

    /**
     * Finds the appearances of the logged-in user and calculates the statistics on them.
     *
     * @param loggedInEmail the email address of the logged-in user
     * @return the statistics of that user
     */
    @Override
    public UserStatsDTO getUserStatistics(String loggedInEmail) {
        return appearanceStatistics.calculateStatistics(appearanceRepository.findByUserEmail(loggedInEmail));
    }
}
