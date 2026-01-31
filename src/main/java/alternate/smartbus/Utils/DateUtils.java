package alternate.smartbus.Utils;

import java.time.LocalDate;

public class DateUtils {

    public static boolean isFutureOrToday(LocalDate date) {
        return !date.isBefore(LocalDate.now());
    }
}
