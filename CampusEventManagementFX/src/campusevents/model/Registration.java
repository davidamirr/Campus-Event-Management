package campusevents.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a participant's registration record for a specific event.
 */
public class Registration {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String registrationId;
    private final String eventId;
    private final Participant participant;
    private RegistrationStatus status;
    private final LocalDateTime createdAt;

    public Registration(String registrationId, String eventId, Participant participant, RegistrationStatus status) {
        this.registrationId = registrationId;
        this.eventId = eventId;
        this.participant = participant;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public String getEventId() {
        return eventId;
    }

    public Participant getParticipant() {
        return participant;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }

    public String getFormattedTimestamp() {
        return createdAt.format(FORMATTER);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s (%s)",
                registrationId, participant.getName(), status, getFormattedTimestamp());
    }
}
