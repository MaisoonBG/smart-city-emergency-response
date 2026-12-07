package smartcity.service;

import java.util.List;

import smartcity.data.EmergencyData;
import smartcity.data.HospitalData;
import smartcity.exception.EmergencyResponseException;
import smartcity.exception.HospitalNotFoundException;
import smartcity.exception.InvalidInputException;
import smartcity.exception.InvalidOperationException;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;
import smartcity.model.Hospital;

/**
 * Business logic for hospital information. Ambulance teams read it and select a hospital
 * for an emergency; hospital attendants keep it up to date.
 *
 * It relies on {@link EmergencyManagementService} to look up emergencies.
 */
public class HospitalManagementService {

    private final EmergencyManagementService emergencyService;
    private final EmergencyData emergencyData;
    private final HospitalData hospitalData;

    /**
     * @param emergencyService service used to look up emergencies
     * @param emergencyData    data tier holding the emergencies
     * @param hospitalData     data tier holding the hospitals
     */
    public HospitalManagementService(EmergencyManagementService emergencyService,
                                     EmergencyData emergencyData, HospitalData hospitalData) {
        this.emergencyService = emergencyService;
        this.emergencyData = emergencyData;
        this.hospitalData = hospitalData;
    }

    /**
     * Retrieves the information (free beds, emergency capacity, specialties) of all hospitals.
     *
     * @return the hospitals known to the system
     */
    public List<Hospital> getHospitalInformation() {
        return hospitalData.getAll();
    }

    /**
     * Searches the hospitals by ID or medical specialty.
     *
     * @param keyword the text to look for
     * @return the matching hospitals
     */
    public List<Hospital> searchHospitals(String keyword) {
        return hospitalData.findByKeyword(keyword);
    }

    /**
     * Selects the hospital that will receive the patients of an emergency. The hospital must
     * have at least as many free beds as there are patients.
     *
     * @param id        ID of the hospital
     * @param emergency the emergency the hospital is selected for
     * @throws HospitalNotFoundException  if there is no hospital with that ID
     * @throws InvalidInputException      if no emergency is given
     * @throws InvalidOperationException  if the emergency is finished or the hospital has too few beds
     */
    public void selectHospital(String id, Emergency emergency) throws EmergencyResponseException {
        if (emergency == null) {
            throw new InvalidInputException("Please choose an emergency first.");
        }
        Emergency stored = emergencyService.getEmergencyDetails(emergency.getIncidentID());
        Hospital hospital = hospitalData.findByID(id == null ? "" : id.trim())
                .orElseThrow(() -> new HospitalNotFoundException(id));

        if (stored.getStatus() == EmergencyStatus.RESOLVED || stored.getStatus() == EmergencyStatus.CLOSED) {
            throw new InvalidOperationException("Emergency " + stored.getIncidentID() + " is already "
                    + stored.getStatus().getLabel().toLowerCase() + ", so no hospital can be selected.");
        }
        if (hospital.getAvailableBeds() < stored.getNoOfPatients()) {
            throw new InvalidOperationException("Hospital " + hospital.getHospitalID() + " has only "
                    + hospital.getAvailableBeds() + " free bed(s) but emergency " + stored.getIncidentID()
                    + " has " + stored.getNoOfPatients() + " patient(s).");
        }
        stored.setTransferredHospital(hospital);
        emergencyData.save();
    }

    /**
     * Updates the information of a hospital.
     *
     * @param id           ID of the hospital
     * @param beds         number of free beds; not negative
     * @param capacity     emergency capacity; not negative
     * @param specialities medical specialties of the hospital
     * @throws HospitalNotFoundException if there is no hospital with that ID
     * @throws InvalidInputException     if a number is negative or the specialties are missing
     */
    public void updateHospitalInformation(String id, int beds, int capacity, List<String> specialities)
            throws EmergencyResponseException {
        if (beds < 0 || capacity < 0) {
            throw new InvalidInputException("Beds and emergency capacity cannot be negative.");
        }
        if (specialities == null) {
            throw new InvalidInputException("Please provide the medical specialties.");
        }
        Hospital hospital = hospitalData.findByID(id == null ? "" : id.trim())
                .orElseThrow(() -> new HospitalNotFoundException(id));
        hospital.setAvailableBeds(beds);
        hospital.setEmergencyCapacity(capacity);
        hospital.setMedicalSpecialties(specialities);
        hospitalData.save();
    }
}
