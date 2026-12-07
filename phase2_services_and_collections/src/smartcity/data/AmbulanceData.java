package smartcity.data;

import java.util.List;
import java.util.Optional;

import smartcity.model.Ambulance;

/**
 * Data tier component that holds every {@link Ambulance} of the system.
 * Ambulances are identified by their position in the list (the first ambulance is number 1).
 */
public class AmbulanceData extends Repository<Ambulance> {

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
}
