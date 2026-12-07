package smartcity;

import java.util.Arrays;

import smartcity.data.AmbulanceData;
import smartcity.data.EmergencyData;
import smartcity.data.HospitalData;
import smartcity.data.PatientTransferData;
import smartcity.exception.EmergencyResponseException;
import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;
import smartcity.model.Hospital;
import smartcity.service.DispatchManagementService;
import smartcity.service.EmergencyManagementService;
import smartcity.service.HospitalManagementService;

/**
 * Entry point. It runs one complete emergency from report to patient transfer using the
 * services and in-memory data classes, and prints each step.
 */
public class Main {
    public static void main(String[] args) {
        HospitalData hospitalData = new HospitalData();
        AmbulanceData ambulanceData = new AmbulanceData();
        EmergencyData emergencyData = new EmergencyData();
        PatientTransferData transferData = new PatientTransferData();

        EmergencyManagementService emergencyService =
                new EmergencyManagementService(emergencyData, transferData, ambulanceData, hospitalData);
        DispatchManagementService dispatchService =
                new DispatchManagementService(emergencyService, emergencyData, ambulanceData);
        HospitalManagementService hospitalService =
                new HospitalManagementService(emergencyService, emergencyData, hospitalData);

        try {
            hospitalData.add(new Hospital("H001", 10, 5, Arrays.asList("Trauma", "Cardiology")));
            hospitalData.add(new Hospital("H002", 4, 2, Arrays.asList("Pediatrics", "Burns")));
            ambulanceData.add(new Ambulance());
            ambulanceData.add(new Ambulance());

            Emergency emergency = emergencyService.reportEmergency("Tahrir Square", "Car collision", 2);
            String id = emergency.getIncidentID();
            System.out.println("Reported: " + emergency);

            dispatchService.reviewReportedEmergency(id);
            dispatchService.verifyReportedEmergency(id, "Traffic accident", "High");
            System.out.println("Verified: " + emergencyService.getEmergencyDetails(id));

            dispatchService.assignAvailableAmbulance(id);
            System.out.println("Ambulance assigned, status: " + emergencyService.getEmergencyStatus(id));

            emergencyService.updateEmergencyStatus(id, EmergencyStatus.ON_SCENE);
            hospitalService.selectHospital("H001", emergency);
            emergencyService.confirmPatientTransfer(id);

            System.out.println("Final: " + emergencyService.getEmergencyDetails(id));
            System.out.println("Hospitals: " + hospitalService.getHospitalInformation());
            System.out.println("Free ambulances: " + dispatchService.countAvailableAmbulances());
            System.out.println("Transfers: " + transferData.getAll());
            System.out.println("Search 'accident': " + emergencyService.searchEmergencies("accident"));
        } catch (EmergencyResponseException e) {
            System.err.println("Operation failed: " + e.getMessage());
        }
    }
}
