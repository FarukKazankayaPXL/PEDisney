package be.pxl.pedisney_api.service;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import be.pxl.pedisney_api.api.dto.FigureAppearancesDTO;
import be.pxl.pedisney_api.api.dto.UserStatsDTO;
import be.pxl.pedisney_api.domain.Appearance;

public class AppearanceStatisticsTest {

    private static final Long MICKEY = 4703L;
    private static final Long DONALD = 6L;

    private AppearanceStatistics statistics;

    @BeforeEach
    public void setUp() {
        statistics = new AppearanceStatistics(new DurationFormatter());
    }

    private Appearance appearance(long id, Long disneyId, String figure, LocalDateTime dateTime) {
        Appearance appearance = new Appearance(figure, disneyId, "50.95", "5.35", dateTime, "note " + id, null);
        appearance.setId(id);
        return appearance;
    }

    private Appearance mickey(long id, LocalDateTime dateTime) {
        return appearance(id, MICKEY, "Mickey Mouse", dateTime);
    }

    private Appearance donald(long id, LocalDateTime dateTime) {
        return appearance(id, DONALD, "Donald Duck", dateTime);
    }

    // ---------- groupByFigure ----------

    @Test
    public void groupByFigure_noAppearances_returnsEmptyList() {
        // Arrange
        List<Appearance> appearances = List.of();

        // Act
        List<FigureAppearancesDTO> result = statistics.groupByFigure(appearances);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    public void groupByFigure_appearancesOfTwoFigures_groupsOnDisneyId() {
        // Arrange
        List<Appearance> appearances = List.of(
                mickey(1, LocalDateTime.of(2026, 10, 1, 10, 33)),
                donald(2, LocalDateTime.of(2026, 10, 2, 13, 50)),
                mickey(3, LocalDateTime.of(2026, 10, 3, 17, 7)));

        // Act
        List<FigureAppearancesDTO> result = statistics.groupByFigure(appearances);

        // Assert
        assertEquals(2, result.size());
        assertEquals("Mickey Mouse", result.get(0).figure());
        assertEquals(MICKEY, result.get(0).disneyId());
        assertEquals(2, result.get(0).appearances().size());
        assertEquals(Long.valueOf(1L), result.get(0).appearances().get(0).appearanceId());
        assertEquals(Long.valueOf(3L), result.get(0).appearances().get(1).appearanceId());
        assertEquals("Donald Duck", result.get(1).figure());
        assertEquals(1, result.get(1).appearances().size());
    }

    @Test
    public void groupByFigure_oneAppearance_copiesTheAppearanceDetails() {
        // Arrange
        LocalDateTime dateTime = LocalDateTime.of(2026, 10, 1, 10, 33);
        List<Appearance> appearances = List.of(mickey(7, dateTime));

        // Act
        List<FigureAppearancesDTO> result = statistics.groupByFigure(appearances);

        // Assert
        assertEquals(Long.valueOf(7L), result.get(0).appearances().get(0).appearanceId());
        assertEquals("50.95", result.get(0).appearances().get(0).latitude());
        assertEquals("5.35", result.get(0).appearances().get(0).longitude());
        assertEquals(dateTime, result.get(0).appearances().get(0).dateTime());
        assertEquals("note 7", result.get(0).appearances().get(0).notes());
    }

    // ---------- calculateStatistics ----------

    @Test
    public void calculateStatistics_noAppearances_returnsZerosAndNulls() {
        // Arrange
        List<Appearance> appearances = List.of();

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals(0, stats.totalDisneyFiguresSpotted());
        assertEquals(0, stats.uniqueSpottings());
        assertNull(stats.averageTimeBetweenSpottings());
        assertNull(stats.mostFoundFgures());
    }

    @Test
    public void calculateStatistics_oneAppearance_hasNoAverageButHasMostFoundFigure() {
        // Arrange
        LocalDateTime dateTime = LocalDateTime.of(2026, 10, 1, 10, 33);
        List<Appearance> appearances = List.of(mickey(1, dateTime));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals(1, stats.totalDisneyFiguresSpotted());
        assertEquals(1, stats.uniqueSpottings());
        assertNull(stats.averageTimeBetweenSpottings());
        assertNotNull(stats.mostFoundFgures());
        assertEquals(MICKEY, stats.mostFoundFgures().disneyId());
        assertEquals("Mickey Mouse", stats.mostFoundFgures().name());
        assertEquals(1, stats.mostFoundFgures().amountOfTimesSpotted());
        assertEquals(dateTime, stats.mostFoundFgures().lastTimeSpotted());
    }

    @Test
    public void calculateStatistics_exampleFromAssignment_returnsExpectedStatistics() {
        // Arrange: two equal intervals of 1 day 3 hours 17 minutes
        LocalDateTime third = LocalDateTime.of(2026, 10, 3, 17, 7);
        List<Appearance> appearances = List.of(
                mickey(1, LocalDateTime.of(2026, 10, 1, 10, 33)),
                donald(2, LocalDateTime.of(2026, 10, 2, 13, 50)),
                mickey(3, third));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals(3, stats.totalDisneyFiguresSpotted());
        assertEquals(2, stats.uniqueSpottings());
        assertEquals("1 day 3 hours 17 minutes", stats.averageTimeBetweenSpottings());
        assertEquals(MICKEY, stats.mostFoundFgures().disneyId());
        assertEquals("Mickey Mouse", stats.mostFoundFgures().name());
        assertEquals(2, stats.mostFoundFgures().amountOfTimesSpotted());
        assertEquals(third, stats.mostFoundFgures().lastTimeSpotted());
    }

    @Test
    public void calculateStatistics_unsortedAppearances_averageDoesNotDependOnInputOrder() {
        // Arrange
        List<Appearance> appearances = List.of(
                mickey(3, LocalDateTime.of(2026, 10, 3, 17, 7)),
                mickey(1, LocalDateTime.of(2026, 10, 1, 10, 33)),
                donald(2, LocalDateTime.of(2026, 10, 2, 13, 50)));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals("1 day 3 hours 17 minutes", stats.averageTimeBetweenSpottings());
    }

    @Test
    public void calculateStatistics_unequalGaps_averageIsRoundedDownToMinutes() {
        // Arrange: intervals of 1 and 2 minutes, 90 seconds on average
        List<Appearance> appearances = List.of(
                mickey(1, LocalDateTime.of(2026, 10, 1, 10, 0, 0)),
                mickey(2, LocalDateTime.of(2026, 10, 1, 10, 1, 0)),
                mickey(3, LocalDateTime.of(2026, 10, 1, 10, 3, 0)));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals("1 minute", stats.averageTimeBetweenSpottings());
    }

    @Test
    public void calculateStatistics_twoAppearancesAtTheSameTime_averageIsZeroMinutes() {
        // Arrange
        LocalDateTime sameTime = LocalDateTime.of(2026, 10, 1, 10, 0);
        List<Appearance> appearances = List.of(mickey(1, sameTime), donald(2, sameTime));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals("0 minutes", stats.averageTimeBetweenSpottings());
    }

    @Test
    public void calculateStatistics_differentCounts_mostFoundFigureIsTheMostSpottedOne() {
        // Arrange
        List<Appearance> appearances = List.of(
                mickey(1, LocalDateTime.of(2026, 10, 1, 10, 0)),
                donald(2, LocalDateTime.of(2026, 10, 2, 10, 0)),
                donald(3, LocalDateTime.of(2026, 10, 3, 10, 0)),
                donald(4, LocalDateTime.of(2026, 10, 4, 10, 0)));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals(DONALD, stats.mostFoundFgures().disneyId());
        assertEquals(3, stats.mostFoundFgures().amountOfTimesSpotted());
        assertEquals(LocalDateTime.of(2026, 10, 4, 10, 0), stats.mostFoundFgures().lastTimeSpotted());
    }

    @Test
    public void calculateStatistics_latestAppearanceNotLastInList_lastTimeSpottedIsTheLatest() {
        // Arrange
        LocalDateTime latest = LocalDateTime.of(2026, 12, 1, 8, 0);
        List<Appearance> appearances = List.of(
                mickey(1, latest),
                mickey(2, LocalDateTime.of(2026, 10, 1, 8, 0)));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals(latest, stats.mostFoundFgures().lastTimeSpotted());
    }

    @Test
    public void calculateStatistics_tieBetweenFigures_firstFigureInListWins() {
        // Arrange
        List<Appearance> appearances = List.of(
                donald(1, LocalDateTime.of(2026, 10, 1, 10, 0)),
                mickey(2, LocalDateTime.of(2026, 10, 2, 10, 0)));

        // Act
        UserStatsDTO stats = statistics.calculateStatistics(appearances);

        // Assert
        assertEquals(DONALD, stats.mostFoundFgures().disneyId());
        assertEquals(1, stats.mostFoundFgures().amountOfTimesSpotted());
    }
}
