package be.pxl.pedisney_api.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import be.pxl.pedisney_api.api.dto.UserStatsDTO;
import be.pxl.pedisney_api.domain.Appearance;
import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.repository.AppearanceRepository;
import be.pxl.pedisney_api.service.AppearanceStatistics;
import be.pxl.pedisney_api.service.DurationFormatter;

public class StatisticsServiceImplTest {

    private static final String EMAIL = "disneyrules@hotmail.com";

    private AppearanceRepository appearanceRepository;
    private StatisticsServiceImpl statisticsService;
    private User user;

    @BeforeEach
    public void setUp() {
        appearanceRepository = mock(AppearanceRepository.class);
        statisticsService = new StatisticsServiceImpl(appearanceRepository,
                new AppearanceStatistics(new DurationFormatter()));
        user = new User("disneyfan1", EMAIL, "encoded");
    }

    private Appearance appearance(long id, String figure, long disneyId, LocalDateTime dateTime) {
        Appearance appearance = new Appearance(figure, disneyId, "50.9", "5.3", dateTime, "", user);
        appearance.setId(id);
        return appearance;
    }

    @Test
    public void getUserStatistics_userHasAppearances_calculatesStatisticsOnThoseAppearances() {
        // Arrange
        when(appearanceRepository.findByUserEmail(EMAIL)).thenReturn(List.of(
                appearance(1, "Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 1, 10, 33)),
                appearance(2, "Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 2, 13, 50))));

        // Act
        UserStatsDTO result = statisticsService.getUserStatistics(EMAIL);

        // Assert
        assertEquals(2, result.totalDisneyFiguresSpotted());
        assertEquals(1, result.uniqueSpottings());
        assertEquals("1 day 3 hours 17 minutes", result.averageTimeBetweenSpottings());
        assertEquals("Mickey Mouse", result.mostFoundFgures().name());
    }

    @Test
    public void getUserStatistics_userHasNoAppearances_returnsZeroStatistics() {
        // Arrange
        when(appearanceRepository.findByUserEmail(EMAIL)).thenReturn(List.of());

        // Act
        UserStatsDTO result = statisticsService.getUserStatistics(EMAIL);

        // Assert
        assertEquals(0, result.totalDisneyFiguresSpotted());
        assertNull(result.mostFoundFgures());
    }
}
