package smartcity.data;

import java.util.List;
import java.util.Optional;

import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;

/**
 * Data tier component that holds every {@link Emergency} of the system.
 */
public class EmergencyData extends Repository<Emergency> {

    /**
     * Creates the next free incident ID, for example "E001", "E002", ...
     * The number is derived from the IDs already present, so it stays correct
     * however the records were created.
     *
     * @return a new unique incident ID
     */
    public String generateIncidentID() {
        int highest = 0;
        for (Emergency emergency : items) {
            String id = emergency.getIncidentID();
            if (id.startsWith("E")) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException ignored) {
                    // An ID that does not follow the E<number> pattern does not affect numbering.
                }
            }
        }
        return String.format("E%03d", highest + 1);
    }

    /**
     * Finds an emergency by its incident ID (upper or lower case).
     *
     * @param id the incident ID
     * @return the emergency, or an empty Optional when there is none
     */
    public Optional<Emergency> findByID(String id) {
        return items.stream().filter(e -> e.getIncidentID().equalsIgnoreCase(id)).findFirst();
    }

    /**
     * Finds all emergencies that are in a given status.
     *
     * @param status the status to look for
     * @return the matching emergencies
     */
    public List<Emergency> findByStatus(EmergencyStatus status) {
        return search(e -> e.getStatus() == status);
    }

    /**
     * Finds emergencies whose ID, location, description, type or status contains the keyword,
     * ignoring upper and lower case.
     *
     * @param keyword the text to look for
     * @return the matching emergencies
     */
    public List<Emergency> findByKeyword(String keyword) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase();
        return search(e -> contains(e.getIncidentID(), needle)
                || contains(e.getLocation(), needle)
                || contains(e.getDescription(), needle)
                || contains(e.getType(), needle)
                || contains(e.getStatus().getLabel(), needle));
    }

    private static boolean contains(String text, String needle) {
        return text != null && text.toLowerCase().contains(needle);
    }
}
