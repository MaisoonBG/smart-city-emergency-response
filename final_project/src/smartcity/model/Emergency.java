package smartcity.model;

import java.time.LocalDateTime;

/**
 * An emergency that a citizen has reported and that the system follows until it is closed.
 *
 * Associations (from the UML class diagram):
 * - an emergency has at most one ambulance assigned to it (0..1), while one ambulance
 *   may be linked to many emergencies over time (0..*);
 * - an emergency is transferred to at most one hospital (0..1), while one hospital may
 *   receive many emergencies (0..*).
 */
public class Emergency {
    /** Unique identifier of the incident, for example "E001". */
    private String incidentID;
    /** Where the emergency happened. */
    private String location;
    /** When the emergency was reported. */
    private LocalDateTime dateTime;
    /** Free text description given by the reporting citizen. */
    private String description;
    /** Kind of emergency (for example traffic accident or fire); set when the operator verifies it. */
    private String type;
    /** How serious the emergency is; set when the operator verifies it. */
    private String severity;
    /** Number of patients involved. */
    private int noOfPatients;
    /** Current lifecycle state. */
    private EmergencyStatus status;

    /** Ambulance assigned to this emergency, or null when none has been assigned yet. */
    private Ambulance assignedAmbulance;
    /** Hospital the patients are transferred to, or null when none has been selected yet. */
    private Hospital transferredHospital;

    /**
     * Creates a newly reported emergency. The report time is the current time and the
     * status starts as {@link EmergencyStatus#REPORTED}.
     *
     * @param incidentID   unique identifier of the incident
     * @param location     where the emergency happened
     * @param description  description given by the citizen
     * @param noOfPatients number of patients involved
     */
    public Emergency(String incidentID, String location, String description, int noOfPatients) {
        this(incidentID, location, LocalDateTime.now(), description, null, null,
                noOfPatients, EmergencyStatus.REPORTED);
    }

    /**
     * Creates an emergency with every attribute supplied. This constructor is used to
     * rebuild an emergency from stored data.
     *
     * @param incidentID   unique identifier of the incident
     * @param location     where the emergency happened
     * @param dateTime     when the emergency was reported
     * @param description  description given by the citizen
     * @param type         kind of emergency, may be null
     * @param severity     seriousness of the emergency, may be null
     * @param noOfPatients number of patients involved
     * @param status       current lifecycle state
     */
    public Emergency(String incidentID, String location, LocalDateTime dateTime, String description,
                     String type, String severity, int noOfPatients, EmergencyStatus status) {
        this.incidentID = incidentID;
        this.location = location;
        this.dateTime = dateTime;
        this.description = description;
        this.type = type;
        this.severity = severity;
        this.noOfPatients = noOfPatients;
        this.status = status;
    }

    /**
     * Changes the lifecycle state of this emergency.
     *
     * @param newStatus the state the emergency moves to
     */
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

    /**
     * @return a short single line summary of the emergency
     */
    @Override
    public String toString() {
        return "Emergency{" + incidentID + ", " + location + ", type=" + type + ", severity=" + severity
                + ", patients=" + noOfPatients + ", status=" + status + "}";
    }
}
