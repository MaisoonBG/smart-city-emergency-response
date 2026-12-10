package smartcity.data;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import smartcity.exception.DataStorageException;
import smartcity.model.Ambulance;

/**
 * Data tier component that holds every {@link Ambulance} of the system and keeps them in a file.
 * Ambulances are identified by their position in the list (the first ambulance is number 1),
 * which is how other records refer to them.
 *
 * Record format: isAvailable (true or false)
 */
public class AmbulanceData extends FileRepository<Ambulance> {

    /**
     * @param file the file that holds the ambulances
     */
    public AmbulanceData(Path file) {
        super(file);
    }

    /**
     * @return the first ambulance that is free, or an empty Optional when all are busy
     */
    public Optional<Ambulance> findFirstAvailable() {
        return items.stream().filter(Ambulance::isAvailable).findFirst();
    }

    /**
     * @return all ambulances that are currently free
     */
    public List<Ambulance> findAvailable() {
        return search(Ambulance::isAvailable);
    }

    @Override
    protected String toRecord(Ambulance ambulance) {
        return join(String.valueOf(ambulance.isAvailable()));
    }

    @Override
    protected Ambulance fromRecord(String[] fields) throws DataStorageException {
        requireFields(fields, 1);
        return new Ambulance(Boolean.parseBoolean(fields[0].trim()));
    }
}
