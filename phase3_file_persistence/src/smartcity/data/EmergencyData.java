package smartcity.data;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import smartcity.exception.DataStorageException;
import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;
import smartcity.model.Hospital;

/**
 * Data tier component that holds every {@link Emergency} of the system and keeps them in a file.
 * An emergency refers to its ambulance by the ambulance's position in {@link AmbulanceData} and
 * to its hospital by the hospital ID, so those two must be loaded before the emergencies.
 *
 * Record format: incidentID|location|dateTime|description|type|severity|noOfPatients|status|
 * ambulanceIndex|hospitalID (the last two are empty when nothing is assigned)
 */
public class EmergencyData extends FileRepository<Emergency> {

    private final HospitalData hospitals;
    private final AmbulanceData ambulances;

    /**
     * @param file       the file that holds the emergencies
     * @param hospitals  the hospitals that emergencies may refer to
     * @param ambulances the ambulances that emergencies may refer to
     */
    public EmergencyData(Path file, HospitalData hospitals, AmbulanceData ambulances) {
        super(file);
        this.hospitals = hospitals;
        this.ambulances = ambulances;
    }

    /**
     * Creates the next free incident ID, for example "E001", "E002", ...
     * The number is derived from the IDs already present, so it stays correct
     * after the records are loaded from the file.
     *
     * @return a new unique incident ID
     */
    public String generateIncidentID() {
        int highest = 0;
        for (Emergency emergency : items) {
            String id = emergency.getIncidentID();
            if (id.startsWith("E")) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException ignored) {
                    // An ID that does not follow the E<number> pattern does not affect numbering.
                }
            }
        }
        return String.format("E%03d", highest + 1);
    }

    /**
     * Finds an emergency by its incident ID (upper or lower case).
     *
     * @param id the incident ID
     * @return the emergency, or an empty Optional when there is none
     */
    public Optional<Emergency> findByID(String id) {
        return items.stream().filter(e -> e.getIncidentID().equalsIgnoreCase(id)).findFirst();
    }

    /**
     * Finds all emergencies that are in a given status.
     *
     * @param status the status to look for
     * @return the matching emergencies
     */
    public List<Emergency> findByStatus(EmergencyStatus status) {
        return search(e -> e.getStatus() == status);
    }

    /**
     * Finds emergencies whose ID, location, description, type or status contains the keyword,
     * ignoring upper and lower case.
     *
     * @param keyword the text to look for
     * @return the matching emergencies
     */
    public List<Emergency> findByKeyword(String keyword) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase();
        return search(e -> contains(e.getIncidentID(), needle)
                || contains(e.getLocation(), needle)
                || contains(e.getDescription(), needle)
                || contains(e.getType(), needle)
                || contains(e.getStatus().getLabel(), needle));
    }

    @Override
    protected String toRecord(Emergency emergency) {
        int ambulanceIndex = emergency.getAssignedAmbulance() == null
                ? -1 : ambulances.getAll().indexOf(emergency.getAssignedAmbulance());
        String ambulanceField = ambulanceIndex < 0 ? "" : String.valueOf(ambulanceIndex);
        String hospitalField = emergency.getTransferredHospital() == null
                ? "" : emergency.getTransferredHospital().getHospitalID();
        return join(emergency.getIncidentID(),
                emergency.getLocation(),
                emergency.getDateTime().toString(),
                emergency.getDescription(),
                emergency.getType(),
                emergency.getSeverity(),
                String.valueOf(emergency.getNoOfPatients()),
                emergency.getStatus().name(),
                ambulanceField,
                hospitalField);
    }

    @Override
    protected Emergency fromRecord(String[] fields) throws DataStorageException {
        requireFields(fields, 10);

        Ambulance ambulance = null;
        if (!fields[8].isBlank()) {
            int index = Integer.parseInt(fields[8].trim());
            List<Ambulance> all = ambulances.getAll();
            if (index < 0 || index >= all.size()) {
                throw new DataStorageException("Unknown ambulance number " + index + ".");
            }
            ambulance = all.get(index);
        }

        Hospital hospital = null;
        if (!fields[9].isBlank()) {
            String hospitalId = fields[9].trim();
            hospital = hospitals.findByID(hospitalId)
                    .orElseThrow(() -> new DataStorageException("Unknown hospital " + hospitalId + "."));
        }

        Emergency emergency = new Emergency(fields[0], fields[1], LocalDateTime.parse(fields[2].trim()),
                fields[3], emptyToNull(fields[4]), emptyToNull(fields[5]),
                Integer.parseInt(fields[6].trim()), EmergencyStatus.valueOf(fields[7].trim()));
        emergency.setAssignedAmbulance(ambulance);
        emergency.setTransferredHospital(hospital);
        return emergency;
    }

    private static boolean contains(String text, String needle) {
        return text != null && text.toLowerCase().contains(needle);
    }
}
