package alternate.smartbus.Utils;


public class ValidationUtils {

    public static boolean isTimeValid(String time) {
        return time.matches("^([01]\\d|2[0-3]):[0-5]\\d$");
    }

    public static boolean isNumber(String value) {
        return value.matches("\\d+");
    }
}
