package smartcity;

import java.util.Arrays;

import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;
import smartcity.model.Hospital;
import smartcity.model.PatientTransfer;

/**
 * Phase 1 smoke test: confirms the model classes compile and link together.
 */
public class Main {
    public static void main(String[] args) {
        Emergency emergency = new Emergency("E001", "Tahrir Square", "Car accident", 2);
        Ambulance ambulance = new Ambulance();
        Hospital hospital = new Hospital("H001", 10, 5, Arrays.asList("Trauma", "Cardiology"));

        emergency.setAssignedAmbulance(ambulance);
        emergency.setTransferredHospital(hospital);
        emergency.updateStatus(EmergencyStatus.RESPONDING);

        PatientTransfer transfer = new PatientTransfer("T001", emergency, ambulance, hospital);

        System.out.println(emergency);
        System.out.println(ambulance);
        System.out.println(hospital);
        System.out.println(transfer);
    }
}
