package be.pxl.pedisney_api.service;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DurationFormatterTest {

    private DurationFormatter formatter;

    @BeforeEach
    public void setUp() {
        formatter = new DurationFormatter();
    }

    @Test
    public void format_daysHoursAndMinutes_returnsAllUnits() {
        // Arrange
        Duration duration = Duration.ofDays(1).plusHours(3).plusMinutes(17);

        // Act
        String result = formatter.format(duration);

        // Assert
        assertEquals("1 day 3 hours 17 minutes", result);
    }

    @Test
    public void format_zeroDuration_returnsZeroMinutes() {
        // Arrange
        Duration duration = Duration.ZERO;

        // Act
        String result = formatter.format(duration);

        // Assert
        assertEquals("0 minutes", result);
    }

    @Test
    public void format_lessThanOneMinute_secondsAreTruncated() {
        // Arrange
        Duration duration = Duration.ofSeconds(59);

        // Act
        String result = formatter.format(duration);

        // Assert
        assertEquals("0 minutes", result);
    }

    @Test
    public void format_oneMinuteAndSeconds_secondsAreTruncated() {
        // Arrange
        Duration duration = Duration.ofSeconds(119);

        // Act
        String result = formatter.format(duration);

        // Assert
        assertEquals("1 minute", result);
    }

    @Test
    public void format_amountOfOne_usesSingularForms() {
        // Arrange
        Duration oneMinute = Duration.ofMinutes(1);
        Duration oneHour = Duration.ofHours(1);
        Duration oneDay = Duration.ofDays(1);

        // Act
        String minute = formatter.format(oneMinute);
        String hour = formatter.format(oneHour);
        String day = formatter.format(oneDay);

        // Assert
        assertEquals("1 minute", minute);
        assertEquals("1 hour", hour);
        assertEquals("1 day", day);
    }

    @Test
    public void format_amountMoreThanOne_usesPluralForms() {
        // Arrange
        Duration twoMinutes = Duration.ofMinutes(2);
        Duration fiveHours = Duration.ofHours(5);
        Duration threeDays = Duration.ofDays(3);

        // Act
        String minutes = formatter.format(twoMinutes);
        String hours = formatter.format(fiveHours);
        String days = formatter.format(threeDays);

        // Assert
        assertEquals("2 minutes", minutes);
        assertEquals("5 hours", hours);
        assertEquals("3 days", days);
    }

    @Test
    public void format_unitWithValueZero_unitIsLeftOut() {
        // Arrange
        Duration daysAndMinutes = Duration.ofDays(1).plusMinutes(5);
        Duration daysAndHours = Duration.ofDays(2).plusHours(4);

        // Act
        String first = formatter.format(daysAndMinutes);
        String second = formatter.format(daysAndHours);

        // Assert
        assertEquals("1 day 5 minutes", first);
        assertEquals("2 days 4 hours", second);
    }

    @Test
    public void format_sixtyMinutes_becomesOneHour() {
        // Arrange
        Duration duration = Duration.ofMinutes(60);

        // Act
        String result = formatter.format(duration);

        // Assert
        assertEquals("1 hour", result);
    }

    @Test
    public void format_twentyFiveHours_rollsOverToDays() {
        // Arrange
        Duration duration = Duration.ofHours(25);

        // Act
        String result = formatter.format(duration);

        // Assert
        assertEquals("1 day 1 hour", result);
    }

    @Test
    public void format_veryLongDuration_returnsDaysHoursAndMinutes() {
        // Arrange
        Duration duration = Duration.ofDays(400).plusHours(23).plusMinutes(59);

        // Act
        String result = formatter.format(duration);

        // Assert
        assertEquals("400 days 23 hours 59 minutes", result);
    }

    @Test
    public void format_negativeDuration_throwsIllegalArgumentException() {
        // Arrange
        Duration duration = Duration.ofMinutes(-5);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> formatter.format(duration));
    }

    @Test
    public void format_null_throwsIllegalArgumentException() {
        // Arrange
        Duration duration = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> formatter.format(duration));
    }
}
