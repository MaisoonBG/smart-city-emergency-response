package smartcity.model;

import java.time.LocalDateTime;

/**
 * An emergency reported by a citizen and handled by the system.
 */
public class Emergency {
    private String incidentID;
    private String location;
    private LocalDateTime dateTime;
    private String description;
    private String type;
    private String severity;
    private int noOfPatients;
    private EmergencyStatus status;

    // Associations from the class diagram
    private Ambulance assignedAmbulance;   // 0..1
    private Hospital transferredHospital;  // 0..1

    public Emergency(String incidentID, String location, String description, int noOfPatients) {
        this.incidentID = incidentID;
        this.location = location;
        this.description = description;
        this.noOfPatients = noOfPatients;
        this.dateTime = LocalDateTime.now();
        this.status = EmergencyStatus.REPORTED;
    }

    public void updateStatus(EmergencyStatus newStatus) {
        this.status = newStatus;
    }

    public String getIncidentID() { return incidentID; }
    public String getLocation() { return location; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public String getSeverity() { return severity; }
    public int getNoOfPatients() { return noOfPatients; }
    public EmergencyStatus getStatus() { return status; }
    public Ambulance getAssignedAmbulance() { return assignedAmbulance; }
    public Hospital getTransferredHospital() { return transferredHospital; }

    public void setLocation(String location) { this.location = location; }
    public void setDescription(String description) { this.description = description; }
    public void setType(String type) { this.type = type; }
    public void setSeverity(String severity) { this.severity = severity; }
    public void setNoOfPatients(int noOfPatients) { this.noOfPatients = noOfPatients; }
    public void setAssignedAmbulance(Ambulance assignedAmbulance) { this.assignedAmbulance = assignedAmbulance; }
    public void setTransferredHospital(Hospital transferredHospital) { this.transferredHospital = transferredHospital; }

    @Override
    public String toString() {
        return "Emergency{" + incidentID + ", " + location + ", " + type + ", severity=" + severity
                + ", patients=" + noOfPatients + ", status=" + status + "}";
    }
}
