package campusevents.model.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete Observer: Captures participant-facing notices (confirmations, waitlist updates, promotions, cancellations).
 */
public class ParticipantNotifier implements EventObserver {
    private final List<String> notices = new ArrayList<>();

    @Override
    public void onEventChanged(EventNotification notification) {
        switch (notification.getType()) {
            case REGISTRATION_CONFIRMED:
            case WAITLIST_ADDED:
            case WAITLIST_PROMOTED:
            case REGISTRATION_CANCELLED:
            case EVENT_CLOSED:
                String notice = String.format("[%s] NOTICE to %s | %s (%s) -> %s (Seats left: %d)",
                        notification.getTimestamp(),
                        notification.getParticipantId() == null ? "ALL" : notification.getParticipantId(),
                        notification.getEventTitle(),
                        notification.getEventId(),
                        notification.getMessage(),
                        notification.getAvailableSeats());
                notices.add(notice);
                break;
            default:
                break;
        }
    }

    public List<String> getNotices() {
        return Collections.unmodifiableList(notices);
    }

    public List<String> getRecentNotices(int count) {
        int start = Math.max(0, notices.size() - count);
        return Collections.unmodifiableList(notices.subList(start, notices.size()));
    }
}
