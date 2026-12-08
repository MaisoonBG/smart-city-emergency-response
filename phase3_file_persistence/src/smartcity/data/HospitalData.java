package smartcity.data;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import smartcity.exception.DataStorageException;
import smartcity.model.Hospital;

/**
 * Data tier component that holds every {@link Hospital} of the system and keeps them in a file.
 *
 * Record format: hospitalID|availableBeds|emergencyCapacity|specialty;specialty;...
 */
public class HospitalData extends FileRepository<Hospital> {

    /**
     * @param file the file that holds the hospitals
     */
    public HospitalData(Path file) {
        super(file);
    }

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

    @Override
    protected String toRecord(Hospital hospital) {
        // Specialties are stored in one field separated by ';', so a ';' inside a name is replaced.
        String specialties = hospital.getMedicalSpecialties().stream()
                .map(s -> s.replace(';', ','))
                .collect(Collectors.joining(";"));
        return join(hospital.getHospitalID(),
                String.valueOf(hospital.getAvailableBeds()),
                String.valueOf(hospital.getEmergencyCapacity()),
                specialties);
    }

    @Override
    protected Hospital fromRecord(String[] fields) throws DataStorageException {
        requireFields(fields, 4);
        List<String> specialties = new ArrayList<>();
        for (String specialty : fields[3].split(";")) {
            if (!specialty.isBlank()) {
                specialties.add(specialty.trim());
            }
        }
        return new Hospital(fields[0], Integer.parseInt(fields[1].trim()),
                Integer.parseInt(fields[2].trim()), specialties);
    }
}
