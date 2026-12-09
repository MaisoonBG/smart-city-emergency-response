package smartcity;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

import smartcity.data.AmbulanceData;
import smartcity.data.EmergencyData;
import smartcity.data.HospitalData;
import smartcity.data.PatientTransferData;
import smartcity.exception.DataStorageException;
import smartcity.model.Ambulance;
import smartcity.model.Hospital;
import smartcity.service.DispatchManagementService;
import smartcity.service.EmergencyManagementService;
import smartcity.service.HospitalManagementService;

/**
 * Builds and connects every part of the system:
 * the data tier (four data classes that read and write the data files) and the logic tier
 * (three services that use them). The presentation tier receives one context and uses the
 * services it provides, so no screen needs to know how the data is stored.
 *
 * When the hospital or ambulance files do not exist or are empty, a default set of hospitals
 * and ambulances is created so the system is usable straight away.
 */
public class ApplicationContext {

    /** Folder that holds the data files unless another one is given. */
    public static final Path DEFAULT_DATA_FOLDER = Paths.get("data");

    private final HospitalData hospitalData;
    private final AmbulanceData ambulanceData;
    private final EmergencyData emergencyData;
    private final PatientTransferData transferData;

    private final EmergencyManagementService emergencyService;
    private final DispatchManagementService dispatchService;
    private final HospitalManagementService hospitalService;

    /**
     * Creates the system using the default "data" folder.
     *
     * @throws DataStorageException if the data files cannot be read or written
     */
    public ApplicationContext() throws DataStorageException {
        this(DEFAULT_DATA_FOLDER);
    }

    /**
     * Creates the system using the data files of the given folder.
     *
     * @param dataFolder the folder that holds (or will hold) the data files
     * @throws DataStorageException if the data files cannot be read or written
     */
    public ApplicationContext(Path dataFolder) throws DataStorageException {
        hospitalData = new HospitalData(dataFolder.resolve("hospitals.txt"));
        ambulanceData = new AmbulanceData(dataFolder.resolve("ambulances.txt"));
        emergencyData = new EmergencyData(dataFolder.resolve("emergencies.txt"), hospitalData, ambulanceData);
        transferData = new PatientTransferData(dataFolder.resolve("patient_transfers.txt"),
                emergencyData, ambulanceData, hospitalData);

        // Records that are referred to are loaded before the records that refer to them.
        hospitalData.load();
        ambulanceData.load();
        emergencyData.load();
        transferData.load();

        createDefaultDataWhenEmpty();

        emergencyService = new EmergencyManagementService(emergencyData, transferData, ambulanceData, hospitalData);
        dispatchService = new DispatchManagementService(emergencyService, emergencyData, ambulanceData);
        hospitalService = new HospitalManagementService(emergencyService, emergencyData, hospitalData);
    }

    /**
     * @return the service for reporting and following emergencies
     */
    public EmergencyManagementService getEmergencyService() {
        return emergencyService;
    }

    /**
     * @return the service for reviewing, verifying and dispatching
     */
    public DispatchManagementService getDispatchService() {
        return dispatchService;
    }

    /**
     * @return the service for hospital information
     */
    public HospitalManagementService getHospitalService() {
        return hospitalService;
    }

    /**
     * Creates three hospitals and five ambulances when none are stored yet.
     */
    private void createDefaultDataWhenEmpty() throws DataStorageException {
        if (hospitalData.isEmpty()) {
            hospitalData.add(new Hospital("H001", 12, 6, Arrays.asList("Trauma", "Cardiology", "General Surgery")));
            hospitalData.add(new Hospital("H002", 8, 4, Arrays.asList("Pediatrics", "Burns", "Emergency Medicine")));
            hospitalData.add(new Hospital("H003", 20, 10, Arrays.asList("Neurology", "Orthopedics", "Intensive Care")));
        }
        if (ambulanceData.isEmpty()) {
            for (int i = 0; i < 5; i++) {
                ambulanceData.add(new Ambulance());
            }
        }
    }
}
