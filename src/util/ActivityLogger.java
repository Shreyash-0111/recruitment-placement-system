package util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple file-based activity log: logs/activity_log.txt
 * Example line:
 * 2026-12-18 10:30:15 | Candidate Created: CAN-2026-0021
 * A logging problem must never crash the application, so errors are only printed.
 */
public class ActivityLogger {

    private static final String LOG_DIR  = "logs";
    private static final String LOG_FILE = LOG_DIR + File.separator + "activity_log.txt";
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ActivityLogger() { }

    public static synchronized void log(String message) {
        new File(LOG_DIR).mkdirs();
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {   // true = append
            out.println(LocalDateTime.now().format(FORMAT) + " | " + message);
        } catch (IOException e) {
            System.err.println("Warning: could not write activity log: " + e.getMessage());
        }
    }
}
