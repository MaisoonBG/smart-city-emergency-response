package smartcity;

import java.nio.file.Path;
import java.nio.file.Paths;

import smartcity.data.AmbulanceData;
import smartcity.data.EmergencyData;
import smartcity.data.HospitalData;
import smartcity.data.PatientTransferData;
import smartcity.exception.EmergencyResponseException;
import smartcity.model.Emergency;
import smartcity.service.EmergencyManagementService;

/**
 * Entry point. It loads the data files from the "data" folder, reports a new emergency
 * (which is written to the file straight away) and prints what is stored.
 */
public class Main {
    public static void main(String[] args) {
        Path folder = Paths.get("data");

        HospitalData hospitalData = new HospitalData(folder.resolve("hospitals.txt"));
        AmbulanceData ambulanceData = new AmbulanceData(folder.resolve("ambulances.txt"));
        EmergencyData emergencyData = new EmergencyData(folder.resolve("emergencies.txt"), hospitalData, ambulanceData);
        PatientTransferData transferData = new PatientTransferData(folder.resolve("patient_transfers.txt"),
                emergencyData, ambulanceData, hospitalData);

        try {
            // The order matters: records that are referred to must be loaded before the records that refer to them.
            hospitalData.load();
            ambulanceData.load();
            emergencyData.load();
            transferData.load();

            System.out.println("Loaded " + hospitalData.size() + " hospitals, " + ambulanceData.size()
                    + " ambulances, " + emergencyData.size() + " emergencies and "
                    + transferData.size() + " transfers.");

            EmergencyManagementService emergencyService =
                    new EmergencyManagementService(emergencyData, transferData, ambulanceData, hospitalData);
            Emergency emergency = emergencyService.reportEmergency("Nile Corniche", "Kitchen fire in an apartment", 1);
            System.out.println("Reported and stored: " + emergency);

            for (Emergency stored : emergencyService.getAllEmergencies()) {
                System.out.println(stored);
            }
            System.out.println("Search 'fire': " + emergencyService.searchEmergencies("fire"));
        } catch (EmergencyResponseException e) {
            System.err.println("Operation failed: " + e.getMessage());
        }
    }
}
