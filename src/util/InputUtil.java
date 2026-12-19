package util;

import java.util.Scanner;

/** Safe console input. Re-asks instead of crashing on bad numbers. */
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
}
