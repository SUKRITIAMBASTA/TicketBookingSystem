package util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class ConsoleInputHelper {
    private static final Scanner sc = new Scanner(System.in);
    public static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // Regex for email validation
    private static final Pattern emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    // ✅ Read any string input
    public static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    // ✅ Read an integer with validation
    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid number. Please try again.");
            }
        }
    }

    // ✅ Optional string input: returns oldValue if user presses Enter
    public static String readOptionalString(String prompt, String oldValue) {
        System.out.print(prompt + " (Enter to keep: " + oldValue + "): ");
        String input = sc.nextLine().trim();
        return input.isEmpty() ? oldValue : input;
    }

    // ✅ Read mandatory date input in DD-MM-YYYY format
    public static LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " (DD-MM-YYYY): ");
                return LocalDate.parse(sc.nextLine().trim(), formatter);
            } catch (Exception e) {
                System.out.println("❌ Invalid date format. Please use DD-MM-YYYY.");
            }
        }
    }

    // ✅ Optional date input with default fallback
    public static LocalDate readOptionalDate(String prompt, LocalDate currentDate) {
        while (true) {
            System.out.print(prompt + " (DD-MM-YYYY) [Enter to keep current: " + currentDate.format(formatter) + "]: ");
            String input = sc.nextLine().trim();
            if (input.isEmpty()) return currentDate;
            try {
                return LocalDate.parse(input, formatter);
            } catch (Exception e) {
                System.out.println("❌ Invalid date format. Please use DD-MM-YYYY.");
            }
        }
    }

    // ✅ Time input (HH:mm format)
    public static LocalTime readTime(String prompt) {
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        while (true) {
            try {
                System.out.print(prompt + " (HH:mm): ");
                return LocalTime.parse(sc.nextLine().trim(), timeFormatter);
            } catch (Exception e) {
                System.out.println("❌ Invalid time format. Please use HH:mm (e.g., 08:30).");
            }
        }
    }

    // ✅ Choice-based input (case-insensitive matching)
    public static String readChoice(String prompt, String... validOptions) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            for (String option : validOptions) {
                if (input.equalsIgnoreCase(option)) {
                    return input;
                }
            }
            System.out.println("❌ Invalid option. Try again.");
        }
    }

    // ✅ Email input with validation
    public static String readValidEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = sc.nextLine().trim();
            Matcher matcher = emailPattern.matcher(email);
            if (matcher.matches()) {
                return email;
            } else {
                System.out.println("❌ Invalid email format. Try again (e.g., user@example.com).");
            }
        }
    }
}

