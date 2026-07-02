import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
public class RobotLogger {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private RobotLogger() {}
    public static synchronized void log(String message) {
        System.out.printf("[%s] %s%n", LocalTime.now().format(FMT), message);
    }
}
