package smartcity.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A hospital that can receive the patients of an emergency.
 * Hospital staff keep its bed numbers, emergency capacity and specialties up to date.
 */
public class Hospital {
    /** Unique identifier of the hospital, for example "H001". */
    private String hospitalID;
    /** Number of beds that are currently free. */
    private int availableBeds;
    /** Number of emergency cases the hospital can handle at the same time. */
    private int emergencyCapacity;
    /** Medical fields the hospital covers, for example "Trauma" or "Cardiology". */
    private List<String> medicalSpecialties;

    /**
     * Creates a hospital.
     *
     * @param hospitalID         unique identifier of the hospital
     * @param availableBeds      number of free beds
     * @param emergencyCapacity  number of emergency cases it can handle
     * @param medicalSpecialties medical fields covered; the list is copied
     */
    public Hospital(String hospitalID, int availableBeds, int emergencyCapacity, List<String> medicalSpecialties) {
        this.hospitalID = hospitalID;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.medicalSpecialties = new ArrayList<>(medicalSpecialties);
    }

    public String getHospitalID() { return hospitalID; }
    public int getAvailableBeds() { return availableBeds; }
    public int getEmergencyCapacity() { return emergencyCapacity; }

    /**
     * @return a read-only view of the medical specialties of this hospital
     */
    public List<String> getMedicalSpecialties() {
        return Collections.unmodifiableList(medicalSpecialties);
    }

    public void setAvailableBeds(int availableBeds) { this.availableBeds = availableBeds; }
    public void setEmergencyCapacity(int emergencyCapacity) { this.emergencyCapacity = emergencyCapacity; }

    /**
     * Replaces the medical specialties of this hospital.
     *
     * @param medicalSpecialties the new specialties; the list is copied
     */
    public void setMedicalSpecialties(List<String> medicalSpecialties) {
        this.medicalSpecialties = new ArrayList<>(medicalSpecialties);
    }

    /**
     * @return a short summary of the hospital
     */
    @Override
    public String toString() {
        return "Hospital{" + hospitalID + ", beds=" + availableBeds + ", capacity=" + emergencyCapacity
                + ", specialties=" + medicalSpecialties + "}";
    }
}
