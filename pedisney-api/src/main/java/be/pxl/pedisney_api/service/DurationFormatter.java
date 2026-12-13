package be.pxl.pedisney_api.service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

/**
 * Converts a {@link Duration} to text, e.g. "1 day 3 hours 17 minutes".
 */
@Component
public class DurationFormatter {

    /**
     * Converts a duration to text.
     *
     *
     * @param duration the duration: must not be {@code null} or negative
     * @return the duration in days, hours and minutes
     * @throws IllegalArgumentException if the duration is {@code null} or negative
     */
    public String format(Duration duration) {
        if (duration == null) {
            throw new IllegalArgumentException("Duration must not be null");
        }
        if (duration.isNegative()) {
            throw new IllegalArgumentException("Duration must not be negative");
        }
        List<String> parts = new ArrayList<>();
        addPart(parts, duration.toDays(), "day");
        addPart(parts, duration.toHoursPart(), "hour");
        addPart(parts, duration.toMinutesPart(), "minute");
        if (parts.isEmpty()) {
            return "0 minutes";
        }
        return String.join(" ", parts);
    }

    /**
     * Adds "amount unit" to the list, but only if the amount is greater than 0. For exactly 1 the
     * unit is singular ("1 day"), otherwise plural ("2 days").
     *
     * @param parts the list the part is added to
     * @param amount the amount of this unit
     * @param unit the unit in singular, e.g. "day"
     */
    private void addPart(List<String> parts, long amount, String unit) {
        if (amount > 0) {
            parts.add(amount + " " + unit + (amount == 1 ? "" : "s"));
        }
    }
}
