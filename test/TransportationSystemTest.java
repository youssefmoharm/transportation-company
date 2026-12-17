import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Dependency-free tests. They read and write the data files in the current
 * directory, so run them from an empty temporary folder:
 *   javac -d out *.java test/*.java
 *   cd "$(mktemp -d)" && java -ea -cp /path/to/out TransportationSystemTest
 */
public class TransportationSystemTest {
    private static int passed = 0;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
    }

    private static List<String> lines(String file) throws IOException {
        Path p = Path.of(file);
        return Files.exists(p) ? Files.readAllLines(p) : List.of();
    }

    public static void main(String[] args) throws IOException {
        check(lines("passenger_credentials.txt").isEmpty(), "run from an empty folder");

        // hashing
        String h = Credentials.hash("secret");
        check(h.startsWith("pbkdf2$") && h.indexOf(':') < 0, "hash has no ':' so the file format is safe");
        check(!h.equals(Credentials.hash("secret")), "salted: same password gives different hashes");
        check(Credentials.matches("secret", h), "hash verifies");
        check(!Credentials.matches("Secret", h), "wrong password rejected");
        check(!Credentials.matches("1234", "1234"), "plain-text entries are never accepted");
        check(!Credentials.matches("1234", "pbkdf2$broken"), "malformed hash rejected");

        // field validation
        check(Credentials.isSafeField("Cairo"), "normal field ok");
        check(!Credentials.isSafeField("a:b"), "colon rejected");
        check(!Credentials.isSafeField("  "), "blank rejected");

        // registration writes a hash, never the password
        TransportationCompanySystem.registerUser(new Scanner("1\nalice\nsecret1\n"));
        List<String> passengers = lines("passenger_credentials.txt");
        check(passengers.size() == 1, "passenger saved");
        String[] parts = passengers.get(0).split(":");
        check(parts.length == 3 && parts[0].equals("alice"), "passenger line format unchanged");
        check(!passengers.get(0).contains("secret1"), "plain password not on disk");
        check(parts[2].matches("P\\d{4}"), "passenger ID format");

        // duplicate usernames are refused across all account types
        TransportationCompanySystem.registerUser(new Scanner("2\n2\nalice\nsecret2\n"));
        check(lines("Driver.txt").isEmpty(), "duplicate username refused");

        // short passwords refused
        TransportationCompanySystem.registerUser(new Scanner("1\nbob\nabc\n"));
        check(!Credentials.usernameTaken("bob"), "short password refused");

        // bad menu input re-prompts instead of crashing
        TransportationCompanySystem.registerUser(new Scanner("x\n9\n2\n2\ndriver1\npass1234\n"));
        check(lines("Driver.txt").size() == 1 && lines("Driver.txt").get(0).endsWith(":Driver"), "driver saved after bad input");

        // credential checks
        check(TransportationCompanySystem.checkPassengerCredentials("alice", "secret1"), "passenger login");
        check(!TransportationCompanySystem.checkPassengerCredentials("alice", "nope"), "passenger wrong password");
        check(TransportationCompanySystem.checkDriverCredentials("driver1", "pass1234"), "driver login");
        check(!TransportationCompanySystem.checkManagerCredentials("driver1", "pass1234"), "driver is not a manager");

        // IDs are unique
        String id = TransportationCompanySystem.generateUniqueId("E");
        check(id.matches("E\\d{4}") && !Credentials.idTaken(id), "generated ID is unused");

        // trips: save, book a seat, driver sees it
        Trip trip = new Trip(120.0, "Cairo", "Alexandria", "one-way", 2, Vehicle.BUS);
        trip.setAvailableSeats(3);
        trip.setDriverId(TransportationCompanySystem.getDriverId("driver1"));
        trip.setName("driver1");
        TransportationCompanySystem.saveTripDetails(trip);
        check(lines("trip details.txt").size() == 1, "trip saved once");
        TransportationCompanySystem.bookTrip(trip, "alice", new Scanner("no\n"));
        String saved = lines("trip details.txt").get(0);
        check(saved.split(":")[7].equals("2"), "booking decreases seats in the file");
        check(TransportationCompanySystem.getPassengerBookings("alice", "passtrips.txt").size() == 1, "booking recorded");
        check(TransportationCompanySystem.getAssignedTripDetails("driver1").size() == 1, "driver sees assigned trip");

        System.out.println("All " + passed + " checks passed.");
    }
}
