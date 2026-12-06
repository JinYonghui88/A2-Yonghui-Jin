import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Reads and writes versioned, UTF-8 text backups for a day's attractions. */
public final class ParkBackup {
    private static final String HEADER = "PARK\t1";

    private ParkBackup() {
    }

    /**
     * Writes a complete temporary file before replacing the previous backup.
     * @param park park to save
     * @param target destination in an existing directory
     * @return true if the backup was saved successfully
     */
    public static boolean save(Park park, Path target) {
        Path temporary = null;
        try {
            Path destination = target.toAbsolutePath();
            temporary = Files.createTempFile(destination.getParent(), ".park-", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Attraction attraction : park.getAttractions()) {
                    writeAttraction(writer, attraction);
                }
            }
            try {
                Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            System.out.println("Saved park backup to " + target + ".");
            return true;
        } catch (IOException | SecurityException ex) {
            System.out.println("Backup failed for " + target + ": " + ex.getMessage());
            return false;
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException | SecurityException ex) {
                    System.out.println("Could not clean up temporary backup " + temporary + ".");
                }
            }
        }
    }

    private static void writeAttraction(BufferedWriter writer, Attraction attraction) throws IOException {
        // Keep the queue, history and cycle count from the same instant for this attraction.
        synchronized (attraction) {
            String id = attraction.getId();
            String type = attraction instanceof Ride ? "RIDE" : "SHOW";
            writeRow(writer, type, id, attraction.getName(), Integer.toString(attraction.getCapacity()),
                    Integer.toString(attraction.getCycles()));
            Staff staff = attraction.getOperator();
            if (staff != null) {
                writeRow(writer, "OPERATOR", id, staff.getId(), staff.getName(),
                        Integer.toString(staff.getAge()), staff.getRole());
            }
            for (Visitor visitor : attraction.getQueueSnapshot()) {
                writeVisitor(writer, "WAIT", id, visitor);
            }
            for (Visitor visitor : attraction.getHistorySnapshot()) {
                writeVisitor(writer, "SERVED", id, visitor);
            }
            if (attraction instanceof Ride) {
                Ride ride = (Ride) attraction;
                writeRow(writer, "INSPECTION", id, Boolean.toString(ride.isClosed()), ride.getLastInspection());
            }
        }
    }

    private static void writeVisitor(BufferedWriter writer, String type, String attractionId, Visitor visitor)
            throws IOException {
        writeRow(writer, type, attractionId, visitor.getId(), visitor.getName(),
                Integer.toString(visitor.getAge()), visitor.getPassType());
    }

    private static void writeRow(BufferedWriter writer, String... fields) throws IOException {
        for (int index = 0; index < fields.length; index++) {
            if (index > 0) {
                writer.write('\t');
            }
            // Escape the escape character first so literal strings such as "%09" round-trip.
            writer.write(fields[index].replace("%", "%25").replace("\t", "%09")
                    .replace("\r", "%0D").replace("\n", "%0A"));
        }
        writer.newLine();
    }

    /**
     * Rebuilds a fresh park. A damaged record is reported with its line number and skipped.
     * An unreadable or unsupported backup returns an empty park.
     * @param source UTF-8 backup file
     * @return restored park, including recoverable records
     */
    public static Park load(Path source) {
        Park park = new Park();
        try (BufferedReader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            if (!HEADER.equals(reader.readLine())) {
                System.out.println("Cannot restore " + source + ": missing or unsupported backup header.");
                return park;
            }
            String line;
            int lineNumber = 1;
            int skipped = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    restoreRow(park, line);
                } catch (IllegalArgumentException ex) {
                    skipped++;
                    System.out.println("Skipped backup line " + lineNumber + ": " + ex.getMessage());
                }
            }
            System.out.printf("Restored %d attractions and %d served seats from %s; skipped %d records.%n",
                    park.getAttractions().size(), park.getTotalServed(), source, skipped);
            return park;
        } catch (NoSuchFileException ex) {
            System.out.println("Backup file not found: " + source);
        } catch (IOException | SecurityException ex) {
            System.out.println("Could not read backup " + source + ": " + ex.getMessage());
        }
        return new Park();
    }

    private static void restoreRow(Park park, String line) {
        String[] fields = line.split("\t", -1);
        for (int index = 0; index < fields.length; index++) {
            fields[index] = fields[index].replace("%09", "\t").replace("%0D", "\r")
                    .replace("%0A", "\n").replace("%25", "%");
        }
        switch (fields[0]) {
            case "RIDE":
            case "SHOW":
                requireFields(fields, 5);
                int capacity = Integer.parseInt(fields[3]);
                int cycles = Integer.parseInt(fields[4]);
                Attraction attraction = fields[0].equals("RIDE")
                        ? new Ride(fields[1], fields[2], capacity) : new Show(fields[1], fields[2], capacity);
                attraction.restoreCycles(cycles);
                if (!park.register(attraction)) {
                    throw new IllegalArgumentException("Duplicate attraction " + fields[1]);
                }
                break;
            case "OPERATOR":
                requireFields(fields, 6);
                requireAttraction(park, fields[1]).assignOperator(
                        new Staff(fields[2], fields[3], Integer.parseInt(fields[4]), fields[5]));
                break;
            case "WAIT":
            case "SERVED":
                requireFields(fields, 6);
                Attraction destination = requireAttraction(park, fields[1]);
                Visitor visitor = new Visitor(fields[2], fields[3], Integer.parseInt(fields[4]), fields[5]);
                if (fields[0].equals("WAIT")) {
                    destination.joinQueue(visitor);
                } else {
                    destination.recordVisit(visitor);
                }
                break;
            case "INSPECTION":
                requireFields(fields, 4);
                Attraction inspected = requireAttraction(park, fields[1]);
                if (!(inspected instanceof Ride) || !(fields[2].equals("true") || fields[2].equals("false"))) {
                    throw new IllegalArgumentException("Invalid ride inspection state.");
                }
                ((Ride) inspected).restoreInspection(Boolean.parseBoolean(fields[2]), fields[3]);
                break;
            default:
                throw new IllegalArgumentException("Unknown record type '" + fields[0] + "'.");
        }
    }

    private static Attraction requireAttraction(Park park, String id) {
        Attraction attraction = park.lookup(id);
        if (attraction == null) {
            throw new IllegalArgumentException("No attraction registered for " + id + ".");
        }
        return attraction;
    }

    private static void requireFields(String[] fields, int count) {
        if (fields.length != count) {
            throw new IllegalArgumentException(fields[0] + " requires " + count + " fields, found " + fields.length);
        }
    }
}
