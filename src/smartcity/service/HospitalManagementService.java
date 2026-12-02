package smartcity.service;

import java.util.List;

import smartcity.model.Emergency;
import smartcity.model.Hospital;

/**
 * Used by ambulance teams and hospital attendants to manage hospital information.
 * Phase 1: method signatures from the UML; logic comes in later phases.
 */
public class HospitalManagementService {

    public List<Hospital> getHospitalInformation() {
        // TODO Phase 2
        return null;
    }

    public void selectHospital(String id, Emergency emergency) {
        // TODO Phase 2
    }

    public void updateHospitalInformation(String id, int beds, int capacity, List<String> specialities) {
        // TODO Phase 2
    }
}
