package smartcity.data;

import java.util.List;
import java.util.Optional;

import smartcity.model.PatientTransfer;

/**
 * Data tier component that holds every {@link PatientTransfer} of the system.
 */
public class PatientTransferData extends Repository<PatientTransfer> {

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
}
