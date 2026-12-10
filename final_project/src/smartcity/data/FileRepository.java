package smartcity.data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import smartcity.exception.DataStorageException;

/**
 * A {@link Repository} whose records are kept in a text file, one record per line.
 *
 * The file is written with {@link #save()} and read with {@link #load()}. Every record is
 * a line of fields separated by the "|" character. Characters that would break the format
 * (the separator itself, backslashes and line breaks) are escaped with a backslash, so any
 * text a user types can be stored safely.
 *
 * Subclasses only describe how one record becomes a line ({@link #toRecord}) and how a line
 * becomes a record again ({@link #fromRecord}).
 *
 * @param <T> the type of record that is stored
 */
public abstract class FileRepository<T> extends Repository<T> {

    /** Character that separates the fields of a record. */
    private static final char SEPARATOR = '|';
    /** Character that introduces an escape sequence inside a field. */
    private static final char ESCAPE = '\\';

    /** The file that holds the records. */
    protected final Path file;

    /**
     * @param file the file that holds the records; it does not have to exist yet
     */
    protected FileRepository(Path file) {
        this.file = file;
    }

    /**
     * Turns a record into the line that is written to the file.
     * Use {@link #join(String...)} to build the line from the record's fields.
     *
     * @param item the record to convert
     * @return the line for the file, without a line break
     */
    protected abstract String toRecord(T item);

    /**
     * Rebuilds a record from the fields of one line of the file.
     *
     * @param fields the fields of the line, already unescaped
     * @return the record
     * @throws DataStorageException if the fields do not describe a valid record
     */
    protected abstract T fromRecord(String[] fields) throws DataStorageException;

    /**
     * Replaces the records held in memory with the records stored in the file.
     * A file that does not exist yet is treated as empty. Blank lines are skipped.
     *
     * @throws DataStorageException if the file cannot be read or contains an invalid line
     */
    public void load() throws DataStorageException {
        items.clear();
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    items.add(fromRecord(splitFields(line)));
                } catch (DataStorageException e) {
                    throw new DataStorageException("Problem at line " + lineNumber + " of " + file
                            + ": " + e.getMessage(), e);
                } catch (RuntimeException e) {
                    // Number, date or status values that cannot be converted end up here.
                    throw new DataStorageException("Invalid record at line " + lineNumber + " of " + file, e);
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Could not read " + file, e);
        }
    }

    /**
     * Writes all records held in memory to the file, replacing its previous content.
     * The folder of the file is created when it does not exist.
     *
     * @throws DataStorageException if the file cannot be written
     */
    @Override
    public void save() throws DataStorageException {
        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                for (T item : items) {
                    writer.write(toRecord(item));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Could not write " + file, e);
        }
    }

    /**
     * Joins fields into one line, escaping each field. A null field is written as empty text.
     *
     * @param fields the fields of a record
     * @return the line for the file
     */
    protected static String join(String... fields) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                line.append(SEPARATOR);
            }
            line.append(escape(fields[i]));
        }
        return line.toString();
    }

    /**
     * Splits a line into its fields and removes the escaping.
     *
     * @param line a line written by {@link #join(String...)}
     * @return the fields of the line
     */
    protected static String[] splitFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ESCAPE && i + 1 < line.length()) {
                char next = line.charAt(++i);
                if (next == 'n') {
                    current.append('\n');
                } else if (next == 'r') {
                    current.append('\r');
                } else {
                    current.append(next);
                }
            } else if (c == SEPARATOR) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    /**
     * Checks that a line has the expected number of fields.
     *
     * @param fields   the fields of the line
     * @param expected the number of fields a valid record has
     * @throws DataStorageException if the number of fields differs
     */
    protected static void requireFields(String[] fields, int expected) throws DataStorageException {
        if (fields.length != expected) {
            throw new DataStorageException("Expected " + expected + " fields but found " + fields.length + ".");
        }
    }

    /**
     * @param text a stored field
     * @return null when the field is empty, otherwise the field itself
     */
    protected static String emptyToNull(String text) {
        return text == null || text.isEmpty() ? null : text;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
