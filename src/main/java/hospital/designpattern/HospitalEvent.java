package hospital.designpattern;

/** Immutable notification emitted after a hospital operation succeeds. */
public final class HospitalEvent {
    private final String type;
    private final String entityId;

    public HospitalEvent(String type, String entityId) {
        if (type == null || type.isBlank() || entityId == null || entityId.isBlank())
            throw new IllegalArgumentException("Event type and entity ID are required");
        this.type = type;
        this.entityId = entityId;
    }

    public String getType() { return type; }
    public String getEntityId() { return entityId; }
}
