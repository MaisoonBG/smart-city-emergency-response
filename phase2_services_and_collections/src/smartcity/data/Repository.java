package smartcity.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import smartcity.exception.DataStorageException;

/**
 * Generic base class of the data tier. It keeps the records of one kind in an extensible
 * {@link ArrayList} and offers the operations every kind of record needs: adding,
 * listing and searching. The concrete data classes (EmergencyData, HospitalData, ...)
 * inherit this behaviour and add the searches that are specific to their records.
 *
 * @param <T> the type of record that is stored
 */
public abstract class Repository<T> {

    /** The records currently held in memory. */
    protected final List<T> items = new ArrayList<>();

    /**
     * Adds a record and stores the change.
     *
     * @param item the record to add
     * @throws DataStorageException if the change cannot be stored
     */
    public void add(T item) throws DataStorageException {
        items.add(item);
        save();
    }

    /**
     * @return a snapshot of all records; changing the returned list does not change the repository
     */
    public List<T> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    /**
     * Finds all records that satisfy a condition.
     *
     * @param criteria the condition a record must satisfy
     * @return the matching records, possibly empty
     */
    public List<T> search(Predicate<T> criteria) {
        return items.stream().filter(criteria).collect(Collectors.toList());
    }

    /**
     * @return the number of records held
     */
    public int size() {
        return items.size();
    }

    /**
     * @return true when no record is held
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Stores the current records. This base version keeps the records in memory only, so it
     * does nothing; subclasses that keep the records somewhere permanent override it.
     * Callers invoke it after they change a record that is already held.
     *
     * @throws DataStorageException if the records cannot be stored
     */
    public void save() throws DataStorageException {
        // Records live in memory only, so there is nothing to store.
    }
}
