package smartcity.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A hospital that can receive patients from emergencies.
 */
public class Hospital {
    private String hospitalID;
    private int availableBeds;
    private int emergencyCapacity;
    private List<String> medicalSpecialties;

    public Hospital(String hospitalID, int availableBeds, int emergencyCapacity, List<String> medicalSpecialties) {
        this.hospitalID = hospitalID;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.medicalSpecialties = new ArrayList<>(medicalSpecialties);
    }

    public String getHospitalID() { return hospitalID; }
    public int getAvailableBeds() { return availableBeds; }
    public int getEmergencyCapacity() { return emergencyCapacity; }
    public List<String> getMedicalSpecialties() { return medicalSpecialties; }

    public void setAvailableBeds(int availableBeds) { this.availableBeds = availableBeds; }
    public void setEmergencyCapacity(int emergencyCapacity) { this.emergencyCapacity = emergencyCapacity; }
    public void setMedicalSpecialties(List<String> medicalSpecialties) {
        this.medicalSpecialties = new ArrayList<>(medicalSpecialties);
    }

    @Override
    public String toString() {
        return "Hospital{" + hospitalID + ", beds=" + availableBeds + ", capacity=" + emergencyCapacity
                + ", specialties=" + medicalSpecialties + "}";
    }
}
