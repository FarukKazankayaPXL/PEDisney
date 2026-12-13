package be.pxl.pedisney_api.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.IntStream;

import org.springframework.stereotype.Component;

import be.pxl.pedisney_api.api.dto.AppearanceSummaryDTO;
import be.pxl.pedisney_api.api.dto.FigureAppearancesDTO;
import be.pxl.pedisney_api.api.dto.MostFoundFigureDTO;
import be.pxl.pedisney_api.api.dto.UserStatsDTO;
import be.pxl.pedisney_api.domain.Appearance;

/**
 * All calculations with the Java Streaming API live in this class,
 * so they can be tested independently of Spring and the database.
 */
@Component
public class AppearanceStatistics {

    private final DurationFormatter durationFormatter;

    /**
     * Constructor injection
     *
     * @param durationFormatter converts the average time to readable text
     */
    public AppearanceStatistics(DurationFormatter durationFormatter) {
        this.durationFormatter = durationFormatter;
    }

    /**
     * Groups appearances per Disney figure.
     *
     * <p>The stream first maps each appearance to its Disney id and removes duplicates with {@code distinct}. 
     * For each remaining id, {@link FigureAppearancesDTO} is built with the matching appearances. 
     * 
     * @param appearances all appearances (maybe empty)
     * @return per figure the name, the Disney id and its appearances
     */
    public List<FigureAppearancesDTO> groupByFigure(List<Appearance> appearances) {
        return appearances.stream()
                .map(Appearance::getDisneyId)
                .distinct()
                .map(disneyId -> toFigureAppearances(disneyId, appearances))
                .toList();
    }

    /**
     * Calculates all statistics at once.
     *
     * <p>{@code uniqueSpottings} is the number of distinct Disney ids ({@code distinct} + {@code count}).
     * The total is simply the size of the list. The other two values are calculated in separate methods.
     *
     * @param appearances the appearances of one user
     * @return the statistics {@code averageTimeBetweenSpottings} and {@code mostFoundFgures}
     */
    public UserStatsDTO calculateStatistics(List<Appearance> appearances) {
        long uniqueSpottings = appearances.stream()
                .map(Appearance::getDisneyId)
                .distinct()
                .count();
        return new UserStatsDTO(
                appearances.size(),
                uniqueSpottings,
                calculateAverageTimeBetweenSpottings(appearances),
                findMostFoundFigure(appearances));
    }

    /**
     * Builds the {@link FigureAppearancesDTO} for one figure: the name of the figure, the Disney id and a
     * list of summaries of all its appearances {@code AppearanceSummaryDTO::new}.
     *
     * @param disneyId the Disney id of the figure
     * @param appearances all appearances, from which those of this figure are filtered
     * @return the DTO for this figure
     */
    private FigureAppearancesDTO toFigureAppearances(Long disneyId, List<Appearance> appearances) {
        List<Appearance> ofFigure = appearancesOfFigure(disneyId, appearances);
        List<AppearanceSummaryDTO> summaries = ofFigure.stream()
                .map(AppearanceSummaryDTO::new)
                .toList();
        return new FigureAppearancesDTO(ofFigure.get(0).getFigure(), disneyId, summaries);
    }

    /**
     * Calculates the average time between two consecutive spottings.
     *
     * <p>(1) sort all times, (2) with {@code IntStream.range(1, n)} compare each time
     * with the previous one and take the seconds in between, (3) compute {@code average()}. That gives an
     * {@link OptionalDouble}: empty if there are fewer than two times. The average is rounded to
     * whole seconds and converted to text by the {@link DurationFormatter}.
     *
     * @param appearances the appearances of one user
     * @return  "1 day 3 hours 17 minutes" or {@code null}
     */
    private String calculateAverageTimeBetweenSpottings(List<Appearance> appearances) {
        List<LocalDateTime> times = appearances.stream()
                .map(Appearance::getDateTime)
                .sorted()
                .toList();
        OptionalDouble averageSeconds = IntStream.range(1, times.size())
                .mapToLong(i -> Duration.between(times.get(i - 1), times.get(i)).getSeconds())
                .average();
        return averageSeconds.isPresent()
                ? durationFormatter.format(Duration.ofSeconds(Math.round(averageSeconds.getAsDouble())))
                : null;
    }

    /**
     * Finds the figure that was spotted most often.
     *
     * <p>A {@link MostFoundFigureDTO} is created for each distinct figure. These are sorted descending by
     * count and the first one is the most found figure. With equal spottings the figure that appears
     * first in the list wins.
     *
     * @param appearances the appearances of one user
     * @return the most found figure or {@code null}
     */
    private MostFoundFigureDTO findMostFoundFigure(List<Appearance> appearances) {
        return appearances.stream()
                .map(Appearance::getDisneyId)
                .distinct()
                .map(disneyId -> toMostFoundFigure(disneyId, appearances))
                .sorted((x, y) -> Long.compare(y.amountOfTimesSpotted(), x.amountOfTimesSpotted()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Creates the summary for one figure: the Disney id, the name, how often it was spotted and when
     * it was last spotted ({@code max} over all times).
     *
     * @param disneyId the Disney id of the figure
     * @param appearances all appearances
     * @return the summary of this figure
     */
    private MostFoundFigureDTO toMostFoundFigure(Long disneyId, List<Appearance> appearances) {
        List<Appearance> ofFigure = appearancesOfFigure(disneyId, appearances);
        LocalDateTime lastTimeSpotted = ofFigure.stream()
                .map(Appearance::getDateTime)
                .max(LocalDateTime::compareTo)
                .orElseThrow();
        return new MostFoundFigureDTO(disneyId, ofFigure.get(0).getFigure(), ofFigure.size(), lastTimeSpotted);
    }

    /**
     * Helper method that avoids duplicate code: filters the appearances of one Disney figure.
     *
     * @param disneyId the Disney id of the figure
     * @param appearances all appearances
     * @return only the appearances of this figure
     */
    private List<Appearance> appearancesOfFigure(Long disneyId, List<Appearance> appearances) {
        return appearances.stream()
                .filter(appearance -> appearance.getDisneyId().equals(disneyId))
                .toList();
    }
}
