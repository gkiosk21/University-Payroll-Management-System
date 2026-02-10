package util;

import java.time.LocalDate;
import java.time.Period;

public class DateUtil {

    // Full years between two dates (used for seniority)
    public static int fullYearsBetween(LocalDate start, LocalDate end) {
        if (start == null || end == null) return 0;
        return Period.between(start, end).getYears();
    }

    // Check if a child is minor (< 18)
    public static boolean isMinor(LocalDate birthDate) {
        if (birthDate == null) return false;
        return fullYearsBetween(birthDate, LocalDate.now()) < Constants.MINOR_CHILD_MAX_AGE;
    }

    // Check if a date is first day of month
    public static boolean isFirstOfMonth(LocalDate date) {
        return date.getDayOfMonth() == 1;
    }

    // Check if a date is last day of month
    public static boolean isLastOfMonth(LocalDate date) {
        return date.getDayOfMonth() == date.lengthOfMonth();
    }
}
