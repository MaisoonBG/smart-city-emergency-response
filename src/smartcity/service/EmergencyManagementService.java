package smartcity.service;

import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;

/**
 * Used by citizens and ambulance teams to report and follow emergencies.
 * Phase 1: method signatures from the UML; logic comes in later phases.
 */
public class EmergencyManagementService {

    public Emergency reportEmergency(String location, String description, int noOfPatients) {
        // TODO Phase 2: create Emergency, generate ID, store it
        return null;
    }

    public EmergencyStatus getEmergencyStatus(String id) {
        // TODO Phase 2
        return null;
    }

    public Emergency getEmergencyDetails(String id) {
        // TODO Phase 2
        return null;
    }

    public void updateEmergencyStatus(String id, EmergencyStatus status) {
        // TODO Phase 2
    }

    public void confirmPatientTransfer(String id) {
        // TODO Phase 2
    }
}
