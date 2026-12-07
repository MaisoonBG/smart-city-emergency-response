package smartcity.service;

import java.util.List;

import smartcity.data.AmbulanceData;
import smartcity.data.EmergencyData;
import smartcity.exception.EmergencyNotFoundException;
import smartcity.exception.EmergencyResponseException;
import smartcity.exception.InvalidOperationException;
import smartcity.exception.NoAmbulanceAvailableException;
import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;

/**
 * Business logic used by emergency operators to review reported emergencies,
 * verify them and dispatch an available ambulance.
 *
 * It relies on {@link EmergencyManagementService} to look up and update emergencies and on
 * the ambulance data to find a free ambulance.
 */
public class DispatchManagementService {

    private final EmergencyManagementService emergencyService;
    private final EmergencyData emergencyData;
    private final AmbulanceData ambulanceData;

    /**
     * @param emergencyService service used to look up and update emergencies
     * @param emergencyData    data tier holding the emergencies
     * @param ambulanceData    data tier holding the ambulances
     */
    public DispatchManagementService(EmergencyManagementService emergencyService,
                                     EmergencyData emergencyData, AmbulanceData ambulanceData) {
        this.emergencyService = emergencyService;
        this.emergencyData = emergencyData;
        this.ambulanceData = ambulanceData;
    }

    /**
     * Reviews a reported emergency. The review checks that the emergency exists and that it is
     * still open, so that the operator can go on to verify it or dispatch an ambulance.
     *
     * @param id incident ID of the emergency
     * @throws EmergencyNotFoundException if there is no emergency with that ID
     * @throws InvalidOperationException  if the emergency is already resolved or closed
     */
    public void reviewReportedEmergency(String id) throws EmergencyResponseException {
        Emergency emergency = emergencyService.getEmergencyDetails(id);
        if (isFinished(emergency)) {
            throw new InvalidOperationException("Emergency " + emergency.getIncidentID() + " is already "
                    + emergency.getStatus().getLabel().toLowerCase() + " and needs no review.");
        }
    }

    /**
     * Verifies that a reported emergency is genuine; its status becomes
     * {@link EmergencyStatus#VERIFIED}.
     *
     * @param id incident ID of the emergency
     * @throws EmergencyNotFoundException if there is no emergency with that ID
     * @throws InvalidOperationException  if the emergency is not waiting for verification
     */
    public void verifyReportedEmergency(String id) throws EmergencyResponseException {
        verifyReportedEmergency(id, null, null);
    }

    /**
     * Verifies a reported emergency and records its type and severity at the same time.
     *
     * @param id       incident ID of the emergency
     * @param type     kind of emergency; ignored when null or empty
     * @param severity seriousness of the emergency; ignored when null or empty
     * @throws EmergencyNotFoundException if there is no emergency with that ID
     * @throws InvalidOperationException  if the emergency is not waiting for verification
     */
    public void verifyReportedEmergency(String id, String type, String severity)
            throws EmergencyResponseException {
        Emergency emergency = emergencyService.getEmergencyDetails(id);
        if (emergency.getStatus() != EmergencyStatus.REPORTED) {
            throw new InvalidOperationException("Emergency " + emergency.getIncidentID()
                    + " is not waiting for verification (current status: "
                    + emergency.getStatus().getLabel() + ").");
        }
        if (type != null && !type.isBlank()) {
            emergency.setType(type.trim());
        }
        if (severity != null && !severity.isBlank()) {
            emergency.setSeverity(severity.trim());
        }
        emergencyService.updateEmergencyStatus(emergency.getIncidentID(), EmergencyStatus.VERIFIED);
    }

    /**
     * Assigns the first available ambulance to a verified emergency. The ambulance becomes
     * unavailable and the status of the emergency becomes {@link EmergencyStatus#RESPONDING}.
     *
     * @param id incident ID of the emergency
     * @throws EmergencyNotFoundException    if there is no emergency with that ID
     * @throws InvalidOperationException     if the emergency is not verified or already has an ambulance
     * @throws NoAmbulanceAvailableException if every ambulance is busy
     */
    public void assignAvailableAmbulance(String id) throws EmergencyResponseException {
        Emergency emergency = emergencyService.getEmergencyDetails(id);
        if (emergency.getAssignedAmbulance() != null && !isFinished(emergency)) {
            throw new InvalidOperationException("Emergency " + emergency.getIncidentID()
                    + " already has an ambulance assigned.");
        }
        if (emergency.getStatus() != EmergencyStatus.VERIFIED) {
            throw new InvalidOperationException("Emergency " + emergency.getIncidentID()
                    + " must be verified before an ambulance can be assigned (current status: "
                    + emergency.getStatus().getLabel() + ").");
        }
        Ambulance ambulance = ambulanceData.findFirstAvailable()
                .orElseThrow(NoAmbulanceAvailableException::new);
        ambulance.setAvailable(false);
        emergency.setAssignedAmbulance(ambulance);
        ambulanceData.save();
        emergencyService.updateEmergencyStatus(emergency.getIncidentID(), EmergencyStatus.RESPONDING);
    }

    /**
     * Lists every ambulance. An ambulance's number is its position in this list, starting at 1.
     *
     * @return all ambulances
     */
    public List<Ambulance> getAmbulances() {
        return ambulanceData.getAll();
    }

    /**
     * @return the number of ambulances that can be dispatched right now
     */
    public int countAvailableAmbulances() {
        return ambulanceData.findAvailable().size();
    }

    private boolean isFinished(Emergency emergency) {
        return emergency.getStatus() == EmergencyStatus.RESOLVED
                || emergency.getStatus() == EmergencyStatus.CLOSED;
    }
}
