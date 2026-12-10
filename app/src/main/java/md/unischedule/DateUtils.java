package md.unischedule;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

public final class DateUtils {
    private DateUtils() { }

    public static Calendar calendar(String date) {
        if (date == null || !date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw new IllegalArgumentException("Data invalidă");
        }
        String[] parts = date.split("-");
        Calendar result = new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.ROOT);
        result.clear();
        result.setLenient(false);
        result.setFirstDayOfWeek(Calendar.MONDAY);
        result.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                Integer.parseInt(parts[2]), 12, 0, 0);
        result.getTimeInMillis();
        return result;
    }

    public static int dayIndex(String date) {
        switch (calendar(date).get(Calendar.DAY_OF_WEEK)) {
            case Calendar.MONDAY: return 0;
            case Calendar.TUESDAY: return 1;
            case Calendar.WEDNESDAY: return 2;
            case Calendar.THURSDAY: return 3;
            case Calendar.FRIDAY: return 4;
            case Calendar.SATURDAY: return 5;
            case Calendar.SUNDAY: return 6;
            default: throw new IllegalArgumentException("Zi invalidă");
        }
    }

    public static String isoDate(int year, int monthZeroBased, int day) {
        String date = String.format(Locale.ROOT, "%04d-%02d-%02d", year, monthZeroBased + 1, day);
        calendar(date);
        return date;
    }

    public static String label(String date) {
        return Lesson.DAYS[dayIndex(date)] + " • " + date.substring(8) + "."
                + date.substring(5, 7) + "." + date.substring(0, 4);
    }
}
