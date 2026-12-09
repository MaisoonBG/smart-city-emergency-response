package smartcity;

import smartcity.exception.DataStorageException;
import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.Hospital;

/**
 * Entry point. It starts the system, then prints the hospitals, the ambulance availability and
 * the stored emergencies. An optional command line argument is used as a search keyword for
 * the emergencies, for example: java smartcity.Main fire
 */
public class Main {
    public static void main(String[] args) {
        try {
            ApplicationContext context = new ApplicationContext();

            System.out.println("Hospitals:");
            for (Hospital hospital : context.getHospitalService().getHospitalInformation()) {
                System.out.println("  " + hospital);
            }

            int total = context.getDispatchService().getAmbulances().size();
            int free = context.getDispatchService().countAvailableAmbulances();
            System.out.println("Ambulances available: " + free + " of " + total);

            System.out.println("Emergencies:");
            for (Emergency emergency : context.getEmergencyService().getAllEmergencies()) {
                System.out.println("  " + emergency);
            }

            if (args.length > 0) {
                System.out.println("Emergencies matching '" + args[0] + "':");
                for (Emergency emergency : context.getEmergencyService().searchEmergencies(args[0])) {
                    System.out.println("  " + emergency);
                }
            }
        } catch (DataStorageException e) {
            System.err.println("The data files could not be used: " + e.getMessage());
        }
    }
}
