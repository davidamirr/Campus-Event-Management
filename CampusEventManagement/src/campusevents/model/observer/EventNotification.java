package campusevents.model.observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Event payload broadcast to Observer components when event state or capacity changes.
 */
public class EventNotification {
    public enum NotificationType {
        EVENT_CREATED,
        REGISTRATION_CONFIRMED,
        WAITLIST_ADDED,
        WAITLIST_PROMOTED,
        REGISTRATION_CANCELLED,
        POLICY_CHANGED,
        EVENT_CLOSED,
        OPERATION_REJECTED
    }

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final NotificationType type;
    private final String eventId;
    private final String eventTitle;
    private final String participantId;
    private final String message;
    private final int availableSeats;
    private final String timestamp;

    public EventNotification(NotificationType type, String eventId, String eventTitle,
                             String participantId, String message, int availableSeats) {
        this.type = type;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.participantId = participantId;
        this.message = message;
        this.availableSeats = availableSeats;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    public NotificationType getType() {
        return type;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getMessage() {
        return message;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
