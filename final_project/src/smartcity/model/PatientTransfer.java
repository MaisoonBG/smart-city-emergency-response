package smartcity.model;

import java.time.LocalDateTime;

/**
 * Records that the patients of one emergency were transported by an ambulance
 * and received by a hospital.
 *
 * Associations (from the UML class diagram):
 * - the transfer relates to exactly one emergency;
 * - the transfer is carried out by an ambulance ("transports patients");
 * - the transfer is received by a hospital ("receives patients").
 */
public class PatientTransfer {
    /** Unique identifier of the transfer, for example "T001". */
    private String transferID;
    /** When the transfer was confirmed. */
    private LocalDateTime dateTime;

    /** The emergency whose patients were transferred. */
    private Emergency emergency;
    /** The ambulance that transported the patients. */
    private Ambulance ambulance;
    /** The hospital that received the patients. */
    private Hospital hospital;

    /**
     * Creates a transfer that happens now.
     *
     * @param transferID unique identifier of the transfer
     * @param emergency  the emergency the transfer belongs to
     * @param ambulance  the ambulance that transports the patients
     * @param hospital   the hospital that receives the patients
     */
    public PatientTransfer(String transferID, Emergency emergency, Ambulance ambulance, Hospital hospital) {
        this(transferID, LocalDateTime.now(), emergency, ambulance, hospital);
    }

    /**
     * Creates a transfer with an explicit time. Used when rebuilding a transfer from stored data.
     *
     * @param transferID unique identifier of the transfer
     * @param dateTime   when the transfer took place
     * @param emergency  the emergency the transfer belongs to
     * @param ambulance  the ambulance that transported the patients
     * @param hospital   the hospital that received the patients
     */
    public PatientTransfer(String transferID, LocalDateTime dateTime, Emergency emergency,
                           Ambulance ambulance, Hospital hospital) {
        this.transferID = transferID;
        this.dateTime = dateTime;
        this.emergency = emergency;
        this.ambulance = ambulance;
        this.hospital = hospital;
    }

    public String getTransferID() { return transferID; }
    public LocalDateTime getDateTime() { return dateTime; }
    public Emergency getEmergency() { return emergency; }
    public Ambulance getAmbulance() { return ambulance; }
    public Hospital getHospital() { return hospital; }

    /**
     * @return a short summary of the transfer
     */
    @Override
    public String toString() {
        return "PatientTransfer{" + transferID + ", emergency=" + emergency.getIncidentID()
                + ", hospital=" + hospital.getHospitalID() + ", at=" + dateTime + "}";
    }
}
