package campusevents.model.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete Observer: Records a complete chronological audit log of all event, capacity, policy, and error events.
 */
public class AuditLogObserver implements EventObserver {
    private final List<String> auditEntries = new ArrayList<>();

    @Override
    public void onEventChanged(EventNotification notification) {
        String entry = String.format("[%s] AUDIT [%s] Event=%s | Participant=%s | %s | AvailableSeats=%d",
                notification.getTimestamp(),
                notification.getType(),
                notification.getEventId(),
                notification.getParticipantId() == null ? "-" : notification.getParticipantId(),
                notification.getMessage(),
                notification.getAvailableSeats());
        auditEntries.add(entry);
    }

    public List<String> getAuditEntries() {
        return Collections.unmodifiableList(auditEntries);
    }

    public List<String> getRecentEntries(int count) {
        int start = Math.max(0, auditEntries.size() - count);
        return Collections.unmodifiableList(auditEntries.subList(start, auditEntries.size()));
    }
}
