package smartcity.service;

import java.util.List;

import smartcity.data.AmbulanceData;
import smartcity.data.EmergencyData;
import smartcity.data.HospitalData;
import smartcity.data.PatientTransferData;
import smartcity.exception.DataStorageException;
import smartcity.exception.EmergencyNotFoundException;
import smartcity.exception.EmergencyResponseException;
import smartcity.exception.InvalidInputException;
import smartcity.exception.InvalidOperationException;
import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;
import smartcity.model.Hospital;
import smartcity.model.PatientTransfer;

/**
 * Business logic for reporting emergencies and following them until they are closed.
 * It is used by citizens (report an emergency, check its status), emergency operators
 * (review and update status) and ambulance teams (details, status updates and patient
 * transfer confirmation).
 *
 * The other services depend on this one whenever they need to look up or change an emergency.
 */
public class EmergencyManagementService {

    private final EmergencyData emergencyData;
    private final PatientTransferData transferData;
    private final AmbulanceData ambulanceData;
    private final HospitalData hospitalData;

    /**
     * @param emergencyData data tier holding the emergencies
     * @param transferData  data tier holding the patient transfers
     * @param ambulanceData data tier holding the ambulances
     * @param hospitalData  data tier holding the hospitals
     */
    public EmergencyManagementService(EmergencyData emergencyData, PatientTransferData transferData,
                                      AmbulanceData ambulanceData, HospitalData hospitalData) {
        this.emergencyData = emergencyData;
        this.transferData = transferData;
        this.ambulanceData = ambulanceData;
        this.hospitalData = hospitalData;
    }

    /**
     * Reports a new emergency. The emergency gets a new incident ID, the current time and the
     * status {@link EmergencyStatus#REPORTED}.
     *
     * @param location     where the emergency happened; must not be empty
     * @param description  what happened; must not be empty
     * @param noOfPatients number of patients involved; at least 1
     * @return the newly created emergency
     * @throws InvalidInputException if a value is missing or not acceptable
     * @throws DataStorageException  if the emergency cannot be stored
     */
    public Emergency reportEmergency(String location, String description, int noOfPatients)
            throws EmergencyResponseException {
        if (location == null || location.isBlank()) {
            throw new InvalidInputException("Please enter the location of the emergency.");
        }
        if (description == null || description.isBlank()) {
            throw new InvalidInputException("Please describe the emergency.");
        }
        if (noOfPatients < 1) {
            throw new InvalidInputException("The number of patients must be at least 1.");
        }
        Emergency emergency = new Emergency(emergencyData.generateIncidentID(),
                location.trim(), description.trim(), noOfPatients);
        emergencyData.add(emergency);
        return emergency;
    }

    /**
     * Looks up the current status of an emergency.
     *
     * @param id incident ID of the emergency
     * @return the status of the emergency
     * @throws EmergencyNotFoundException if there is no emergency with that ID
     */
    public EmergencyStatus getEmergencyStatus(String id) throws EmergencyNotFoundException {
        return getEmergencyDetails(id).getStatus();
    }

    /**
     * Retrieves an emergency with all its details.
     *
     * @param id incident ID of the emergency (upper or lower case, surrounding spaces ignored)
     * @return the emergency
     * @throws EmergencyNotFoundException if there is no emergency with that ID
     */
    public Emergency getEmergencyDetails(String id) throws EmergencyNotFoundException {
        String cleanId = id == null ? "" : id.trim();
        return emergencyData.findByID(cleanId).orElseThrow(() -> new EmergencyNotFoundException(cleanId));
    }

    /**
     * Changes the status of an emergency. A closed emergency can no longer be changed. When the
     * emergency becomes resolved or closed its ambulance is released so it can be dispatched again.
     *
     * @param id     incident ID of the emergency
     * @param status the new status
     * @throws EmergencyNotFoundException if there is no emergency with that ID
     * @throws InvalidInputException      if no status is given
     * @throws InvalidOperationException  if the emergency is already closed
     * @throws DataStorageException       if the change cannot be stored
     */
    public void updateEmergencyStatus(String id, EmergencyStatus status) throws EmergencyResponseException {
        if (status == null) {
            throw new InvalidInputException("Please choose a status.");
        }
        Emergency emergency = getEmergencyDetails(id);
        if (emergency.getStatus() == EmergencyStatus.CLOSED) {
            throw new InvalidOperationException("Emergency " + emergency.getIncidentID()
                    + " is closed, so its status can no longer be changed.");
        }
        emergency.updateStatus(status);
        emergencyData.save();
        if (status == EmergencyStatus.RESOLVED || status == EmergencyStatus.CLOSED) {
            releaseAmbulance(emergency);
        }
    }

    /**
     * Confirms that the patients of an emergency were handed over to the selected hospital.
     * A patient transfer is recorded, the hospital's free beds are reduced by the number of
     * patients, the emergency becomes resolved and the ambulance is released.
     *
     * @param id incident ID of the emergency
     * @throws EmergencyNotFoundException if there is no emergency with that ID
     * @throws InvalidOperationException  if no ambulance or hospital is assigned, the emergency is
     *                                    already finished, or the hospital has too few beds
     * @throws DataStorageException       if the changes cannot be stored
     */
    public void confirmPatientTransfer(String id) throws EmergencyResponseException {
        Emergency emergency = getEmergencyDetails(id);
        Ambulance ambulance = emergency.getAssignedAmbulance();
        Hospital hospital = emergency.getTransferredHospital();

        if (emergency.getStatus() == EmergencyStatus.RESOLVED || emergency.getStatus() == EmergencyStatus.CLOSED) {
            throw new InvalidOperationException("Emergency " + emergency.getIncidentID()
                    + " is already " + emergency.getStatus().getLabel().toLowerCase() + ".");
        }
        if (ambulance == null) {
            throw new InvalidOperationException("No ambulance has been assigned to emergency "
                    + emergency.getIncidentID() + " yet.");
        }
        if (hospital == null) {
            throw new InvalidOperationException("No hospital has been selected for emergency "
                    + emergency.getIncidentID() + " yet.");
        }
        if (hospital.getAvailableBeds() < emergency.getNoOfPatients()) {
            throw new InvalidOperationException("Hospital " + hospital.getHospitalID() + " has only "
                    + hospital.getAvailableBeds() + " free bed(s) for " + emergency.getNoOfPatients()
                    + " patient(s). Select another hospital.");
        }

        PatientTransfer transfer = new PatientTransfer(transferData.generateTransferID(),
                emergency, ambulance, hospital);
        transferData.add(transfer);

        hospital.setAvailableBeds(hospital.getAvailableBeds() - emergency.getNoOfPatients());
        hospitalData.save();

        emergency.updateStatus(EmergencyStatus.RESOLVED);
        emergencyData.save();
        releaseAmbulance(emergency);
    }

    /**
     * Lists every emergency, newest last.
     *
     * @return all emergencies
     */
    public List<Emergency> getAllEmergencies() {
        return emergencyData.getAll();
    }

    /**
     * Searches the emergencies by ID, location, description, type or status.
     *
     * @param keyword the text to look for
     * @return the matching emergencies
     */
    public List<Emergency> searchEmergencies(String keyword) {
        return emergencyData.findByKeyword(keyword);
    }

    /**
     * Makes the ambulance of an emergency available again, unless the same ambulance is
     * currently working on another emergency that is still open.
     */
    private void releaseAmbulance(Emergency emergency) throws DataStorageException {
        Ambulance ambulance = emergency.getAssignedAmbulance();
        if (ambulance == null || ambulance.isAvailable()) {
            return;
        }
        boolean usedElsewhere = !emergencyData.search(other -> other != emergency
                && other.getAssignedAmbulance() == ambulance
                && other.getStatus() != EmergencyStatus.RESOLVED
                && other.getStatus() != EmergencyStatus.CLOSED).isEmpty();
        if (!usedElsewhere) {
            ambulance.setAvailable(true);
            ambulanceData.save();
        }
    }
}
