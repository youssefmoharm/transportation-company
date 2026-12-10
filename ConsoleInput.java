import java.util.Scanner;

/** Line-based console input that re-prompts on bad values instead of crashing. */
public final class ConsoleInput {
    private ConsoleInput() {
    }

    public static String line(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\nInput closed. Exiting.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    /** Non-empty text without ':' (the file delimiter). */
    public static String field(Scanner scanner, String prompt) {
        while (true) {
            String value = line(scanner, prompt);
            if (Credentials.isSafeField(value)) {
                return value;
            }
            System.out.println("Please enter a value that is not empty and does not contain ':'.");
        }
    }

    public static int integer(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            String value = line(scanner, prompt);
            try {
                int n = Integer.parseInt(value);
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException ignored) {
                // handled below
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    public static double amount(Scanner scanner, String prompt) {
        while (true) {
            String value = line(scanner, prompt);
            try {
                double d = Double.parseDouble(value);
                if (Double.isFinite(d) && d >= 0 && d <= 1_000_000) {
                    return d;
                }
            } catch (NumberFormatException ignored) {
                // handled below
            }
            System.out.println("Please enter an amount from 0 to 1,000,000.");
        }
    }
}
