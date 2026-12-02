package smartcity.model;

/**
 * Lifecycle states of an emergency (matches the «enumeration» in the UML class diagram).
 */
public enum EmergencyStatus {
    REPORTED,
    ON_SCENE,
    RESPONDING,
    RESOLVED,
    CLOSED,
    VERIFIED
}
