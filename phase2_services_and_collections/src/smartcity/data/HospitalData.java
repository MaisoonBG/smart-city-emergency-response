package smartcity.data;

import java.util.List;
import java.util.Optional;

import smartcity.model.Hospital;

/**
 * Data tier component that holds every {@link Hospital} of the system.
 */
public class HospitalData extends Repository<Hospital> {

    /**
     * Finds a hospital by its ID (upper or lower case).
     *
     * @param id the hospital ID
     * @return the hospital, or an empty Optional when there is none
     */
    public Optional<Hospital> findByID(String id) {
        return items.stream().filter(h -> h.getHospitalID().equalsIgnoreCase(id)).findFirst();
    }

    /**
     * Finds hospitals whose ID or one of whose medical specialties contains the keyword,
     * ignoring upper and lower case.
     *
     * @param keyword the text to look for
     * @return the matching hospitals
     */
    public List<Hospital> findByKeyword(String keyword) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase();
        return search(h -> h.getHospitalID().toLowerCase().contains(needle)
                || h.getMedicalSpecialties().stream().anyMatch(s -> s.toLowerCase().contains(needle)));
    }
}
