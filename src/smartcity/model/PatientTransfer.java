package smartcity.model;

import java.time.LocalDateTime;

/**
 * Records the transfer of patients from an emergency to a hospital by an ambulance.
 */
public class PatientTransfer {
    private String transferID;
    private LocalDateTime dateTime;

    // Associations from the class diagram
    private Emergency emergency;  // relates to (1)
    private Ambulance ambulance;  // transports patients
    private Hospital hospital;    // receives patients

    public PatientTransfer(String transferID, Emergency emergency, Ambulance ambulance, Hospital hospital) {
        this.transferID = transferID;
        this.emergency = emergency;
        this.ambulance = ambulance;
        this.hospital = hospital;
        this.dateTime = LocalDateTime.now();
    }

    public String getTransferID() { return transferID; }
    public LocalDateTime getDateTime() { return dateTime; }
    public Emergency getEmergency() { return emergency; }
    public Ambulance getAmbulance() { return ambulance; }
    public Hospital getHospital() { return hospital; }

    @Override
    public String toString() {
        return "PatientTransfer{" + transferID + ", emergency=" + emergency.getIncidentID()
                + ", hospital=" + hospital.getHospitalID() + ", at=" + dateTime + "}";
    }
}
