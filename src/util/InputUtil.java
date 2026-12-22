package util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Safe console input. Re-asks instead of crashing on bad numbers or dates. */
public class InputUtil {

    private static final Scanner SC = new Scanner(System.in);

    private InputUtil() { }

    public static String readString(String prompt) {
        System.out.print(prompt);
        return SC.hasNextLine() ? SC.nextLine().trim() : "";
    }

    public static int readInt(String prompt) {
        while (true) {
            String s = readString(prompt);
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            String s = readString(prompt);
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number (example: 72.5).");
            }
        }
    }

    /** Reads a date in yyyy-MM-dd format. */
    public static LocalDate readDate(String prompt) {
        while (true) {
            String s = readString(prompt);
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  Please enter a date as yyyy-MM-dd (example: 2027-03-31).");
            }
        }
    }

    /** Press Enter to keep the current value. */
    public static String readStringKeep(String label, String current) {
        String s = readString(label + " [" + (current == null ? "" : current) + "]: ");
        return s.isEmpty() ? current : s;
    }

    public static int readIntKeep(String label, int current) {
        while (true) {
            String s = readString(label + " [" + current + "]: ");
            if (s.isEmpty()) {
                return current;
            }
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    public static double readDoubleKeep(String label, double current) {
        while (true) {
            String s = readString(label + " [" + current + "]: ");
            if (s.isEmpty()) {
                return current;
            }
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number (example: 72.5).");
            }
        }
    }

    public static LocalDate readDateKeep(String label, LocalDate current) {
        while (true) {
            String s = readString(label + " [" + current + "] (yyyy-MM-dd): ");
            if (s.isEmpty()) {
                return current;
            }
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  Please enter a date as yyyy-MM-dd (example: 2027-03-31).");
            }
        }
    }
}
