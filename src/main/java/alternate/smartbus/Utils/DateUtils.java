package alternate.smartbus.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class DateUtils {

    // ==== تنسيق التاريخ ====
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ==== التحقق من التاريخ ====
    public static boolean isFutureOrToday(LocalDate date) {
        return date != null && !date.isBefore(LocalDate.now());
    }

    public static boolean isPast(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }

    public static boolean isToday(LocalDate date) {
        return date != null && date.isEqual(LocalDate.now());
    }

    public static boolean isWithinNext7Days(LocalDate date) {
        if (date == null) return false;
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        return !date.isBefore(today) && !date.isAfter(nextWeek);
    }

    public static boolean isWithinNext30Days(LocalDate date) {
        if (date == null) return false;
        LocalDate today = LocalDate.now();
        LocalDate nextMonth = today.plusDays(30);
        return !date.isBefore(today) && !date.isAfter(nextMonth);
    }

    // ==== التحقق من الوقت ====
    public static boolean isValidTime(String time) {
        try {
            LocalTime.parse(time, TIME_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean isTimeInFuture(LocalTime time) {
        return time != null && time.isAfter(LocalTime.now());
    }

    public static boolean isTimeBetween(LocalTime time, LocalTime start, LocalTime end) {
        return time != null && !time.isBefore(start) && !time.isAfter(end);
    }

    // ==== التحقق من التاريخ والوقت ====
    public static boolean isDateTimeInFuture(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    public static boolean isDateTimeInPast(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isBefore(LocalDateTime.now());
    }

    // ==== العمليات الحسابية ====
    public static LocalDate addDays(LocalDate date, int days) {
        return date != null ? date.plusDays(days) : null;
    }

    public static LocalDate subtractDays(LocalDate date, int days) {
        return date != null ? date.minusDays(days) : null;
    }

    public static int daysBetween(LocalDate start, LocalDate end) {
        if (start == null || end == null) return 0;
        return (int) java.time.temporal.ChronoUnit.DAYS.between(start, end);
    }

    public static int hoursBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0;
        return (int) java.time.temporal.ChronoUnit.HOURS.between(start, end);
    }

    public static int minutesBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0;
        return (int) java.time.temporal.ChronoUnit.MINUTES.between(start, end);
    }

    // ==== التنسيق ====
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "N/A";
    }

    public static String formatTime(LocalTime time) {
        return time != null ? time.format(TIME_FORMATTER) : "N/A";
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : "N/A";
    }

    public static String formatDateForDisplay(LocalDate date) {
        if (date == null) return "N/A";

        if (date.isEqual(LocalDate.now())) {
            return "Aujourd'hui";
        } else if (date.isEqual(LocalDate.now().plusDays(1))) {
            return "Demain";
        } else if (date.isEqual(LocalDate.now().minusDays(1))) {
            return "Hier";
        } else {
            return date.format(DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy",
                    Locale.FRENCH));
        }
    }

    public static String formatTimeForDisplay(LocalTime time) {
        if (time == null) return "N/A";
        return time.format(TIME_FORMATTER);
    }

    // ==== التحليل ====
    public static LocalDate parseDate(String dateString) {
        try {
            return LocalDate.parse(dateString, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(dateString);
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    public static LocalTime parseTime(String timeString) {
        try {
            return LocalTime.parse(timeString, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            try {
                return LocalTime.parse(timeString);
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    public static LocalDateTime parseDateTime(String dateTimeString) {
        try {
            return LocalDateTime.parse(dateTimeString, DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(dateTimeString);
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    // ==== التواريخ الخاصة ====
    public static LocalDate getNextMonday() {
        LocalDate today = LocalDate.now();
        return today.with(java.time.DayOfWeek.MONDAY);
    }

    public static LocalDate getFirstDayOfMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }

    public static LocalDate getLastDayOfMonth() {
        return LocalDate.now().withDayOfMonth(
                LocalDate.now().lengthOfMonth()
        );
    }

    public static LocalDate getFirstDayOfWeek() {
        return LocalDate.now().with(java.time.DayOfWeek.MONDAY);
    }

    public static LocalDate getLastDayOfWeek() {
        return LocalDate.now().with(java.time.DayOfWeek.SUNDAY);
    }

    // ==== التحقق من تواريخ الرحلات ====
    public static boolean isValidVoyageDate(LocalDate voyageDate, LocalTime departureTime) {
        if (voyageDate == null || departureTime == null) return false;

        LocalDateTime voyageDateTime = LocalDateTime.of(voyageDate, departureTime);

        if (!isDateTimeInFuture(voyageDateTime)) {
            return false;
        }

        LocalTime workStart = LocalTime.of(5, 0);
        LocalTime workEnd = LocalTime.of(22, 0);
        if (!isTimeBetween(departureTime, workStart, workEnd)) {
            return false;
        }

        return true;
    }

    public static boolean isVoyageWithinBusinessHours(LocalTime departureTime, LocalTime arrivalTime) {
        if (departureTime == null || arrivalTime == null) return false;

        LocalTime businessStart = LocalTime.of(5, 0);
        LocalTime businessEnd = LocalTime.of(23, 0);

        return isTimeBetween(departureTime, businessStart, businessEnd) &&
                isTimeBetween(arrivalTime, businessStart, businessEnd);
    }

    public static boolean isValidTravelDuration(LocalTime departureTime, LocalTime arrivalTime,
                                                int maxHours) {
        if (departureTime == null || arrivalTime == null) return false;

        if (arrivalTime.isBefore(departureTime)) {
            arrivalTime = arrivalTime.plusHours(24);
        }

        int duration = hoursBetween(
                LocalDateTime.of(LocalDate.now(), departureTime),
                LocalDateTime.of(LocalDate.now(), arrivalTime)
        );

        return duration <= maxHours && duration > 0;
    }

    // ==== توليد فترات زمنية ====
    public static List<LocalTime> generateTimeSlots(int intervalMinutes) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime start = LocalTime.of(5, 0);
        LocalTime end = LocalTime.of(22, 0);

        LocalTime current = start;
        while (!current.isAfter(end)) {
            slots.add(current);
            current = current.plusMinutes(intervalMinutes);
        }

        return slots;
    }

    public static List<LocalDate> generateDateRange(LocalDate start, LocalDate end) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = start;

        while (!current.isAfter(end)) {
            dates.add(current);
            current = current.plusDays(1);
        }

        return dates;
    }

    // ==== الحصول على معلومات التاريخ ====
    public static String getDayName(LocalDate date) {
        if (date == null) return "N/A";
        return date.getDayOfWeek().getDisplayName(
                java.time.format.TextStyle.FULL,
                Locale.FRENCH
        );
    }

    public static String getMonthName(LocalDate date) {
        if (date == null) return "N/A";
        return date.getMonth().getDisplayName(
                java.time.format.TextStyle.FULL,
                Locale.FRENCH
        );
    }

    public static int getWeekOfYear(LocalDate date) {
        if (date == null) return 0;
        return date.get(java.time.temporal.WeekFields.ISO.weekOfYear());
    }

    public static int getQuarter(LocalDate date) {
        if (date == null) return 0;
        return (date.getMonthValue() - 1) / 3 + 1;
    }

    // ==== الدوال المساعدة ====
    public static LocalDateTime combineDateAndTime(LocalDate date, LocalTime time) {
        if (date == null || time == null) return null;
        return LocalDateTime.of(date, time);
    }

    public static LocalDate extractDate(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalDate() : null;
    }

    public static LocalTime extractTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalTime() : null;
    }

    public static boolean isWeekend(LocalDate date) {
        if (date == null) return false;
        java.time.DayOfWeek day = date.getDayOfWeek();
        return day == java.time.DayOfWeek.SATURDAY || day == java.time.DayOfWeek.SUNDAY;
    }

    public static boolean isHoliday(LocalDate date) {
        if (date == null) return false;

        // قائمة بالأعياد (يمكن إضافتها حسب الدولة)
        List<LocalDate> holidays = Arrays.asList(
                LocalDate.of(date.getYear(), 1, 1),   // رأس السنة
                LocalDate.of(date.getYear(), 5, 1),   // عيد العمال
                LocalDate.of(date.getYear(), 7, 25),  // عيد الجمهورية
                LocalDate.of(date.getYear(), 12, 25)  // عيد الميلاد
        );

        return holidays.contains(date);
    }

    public static boolean isBusinessDay(LocalDate date) {
        return !isWeekend(date) && !isHoliday(date);
    }

    // ==== حساب العمر ====
    public static int calculateAge(LocalDate birthDate) {
        if (birthDate == null) return 0;
        return java.time.Period.between(birthDate, LocalDate.now()).getYears();
    }

    public static int calculateServiceYears(LocalDate startDate) {
        if (startDate == null) return 0;
        return java.time.Period.between(startDate, LocalDate.now()).getYears();
    }

    // ==== رسائل الخطأ ====
    public static String getDateErrorMessage(LocalDate date) {
        if (date == null) return "الرجاء إدخال تاريخ صحيح";
        if (isPast(date)) return "التاريخ يجب أن يكون في المستقبل";
        if (isHoliday(date)) return "التاريخ عطلة رسمية";
        if (isWeekend(date)) return "التاريخ يوم عطلة نهاية الأسبوع";
        return null;
    }

    public static String getTimeErrorMessage(LocalTime time) {
        if (time == null) return "الرجاء إدخال وقت صحيح";

        LocalTime minTime = LocalTime.of(5, 0);
        LocalTime maxTime = LocalTime.of(22, 0);

        if (time.isBefore(minTime)) return "الوقت يجب أن يكون بعد 5:00 صباحاً";
        if (time.isAfter(maxTime)) return "الوقت يجب أن يكون قبل 10:00 مساءً";
        return null;
    }
}  // ✅ هذا القوس كان ناقصاً!