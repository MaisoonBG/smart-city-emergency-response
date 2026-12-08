package smartcity.data;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import smartcity.exception.DataStorageException;
import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.Hospital;
import smartcity.model.PatientTransfer;

/**
 * Data tier component that holds every {@link PatientTransfer} of the system and keeps them in a file.
 * A transfer refers to its emergency by incident ID, to its ambulance by the ambulance's position
 * in {@link AmbulanceData} and to its hospital by hospital ID, so those must be loaded first.
 *
 * Record format: transferID|dateTime|incidentID|ambulanceIndex|hospitalID
 */
public class PatientTransferData extends FileRepository<PatientTransfer> {

    private final EmergencyData emergencies;
    private final AmbulanceData ambulances;
    private final HospitalData hospitals;

    /**
     * @param file       the file that holds the transfers
     * @param emergencies the emergencies that transfers refer to
     * @param ambulances  the ambulances that transfers refer to
     * @param hospitals   the hospitals that transfers refer to
     */
    public PatientTransferData(Path file, EmergencyData emergencies, AmbulanceData ambulances,
                               HospitalData hospitals) {
        super(file);
        this.emergencies = emergencies;
        this.ambulances = ambulances;
        this.hospitals = hospitals;
    }

    /**
     * Creates the next free transfer ID, for example "T001", "T002", ...
     *
     * @return a new unique transfer ID
     */
    public String generateTransferID() {
        int highest = 0;
        for (PatientTransfer transfer : items) {
            String id = transfer.getTransferID();
            if (id.startsWith("T")) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException ignored) {
                    // An ID that does not follow the T<number> pattern does not affect numbering.
                }
            }
        }
        return String.format("T%03d", highest + 1);
    }

    /**
     * Finds a transfer by its ID (upper or lower case).
     *
     * @param id the transfer ID
     * @return the transfer, or an empty Optional when there is none
     */
    public Optional<PatientTransfer> findByID(String id) {
        return items.stream().filter(t -> t.getTransferID().equalsIgnoreCase(id)).findFirst();
    }

    /**
     * Finds the transfers that belong to an emergency.
     *
     * @param incidentID the incident ID of the emergency
     * @return the transfers of that emergency, possibly empty
     */
    public List<PatientTransfer> findByEmergencyID(String incidentID) {
        return search(t -> t.getEmergency().getIncidentID().equalsIgnoreCase(incidentID));
    }

    @Override
    protected String toRecord(PatientTransfer transfer) {
        return join(transfer.getTransferID(),
                transfer.getDateTime().toString(),
                transfer.getEmergency().getIncidentID(),
                String.valueOf(ambulances.getAll().indexOf(transfer.getAmbulance())),
                transfer.getHospital().getHospitalID());
    }

    @Override
    protected PatientTransfer fromRecord(String[] fields) throws DataStorageException {
        requireFields(fields, 5);

        String incidentId = fields[2].trim();
        Emergency emergency = emergencies.findByID(incidentId)
                .orElseThrow(() -> new DataStorageException("Unknown emergency " + incidentId + "."));

        int index = Integer.parseInt(fields[3].trim());
        List<Ambulance> all = ambulances.getAll();
        if (index < 0 || index >= all.size()) {
            throw new DataStorageException("Unknown ambulance number " + index + ".");
        }

        String hospitalId = fields[4].trim();
        Hospital hospital = hospitals.findByID(hospitalId)
                .orElseThrow(() -> new DataStorageException("Unknown hospital " + hospitalId + "."));

        return new PatientTransfer(fields[0], LocalDateTime.parse(fields[1].trim()),
                emergency, all.get(index), hospital);
    }
}
