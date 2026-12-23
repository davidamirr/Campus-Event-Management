package campusevents.model.observer;

/**
 * Observer Pattern: Listener interface for independent reactions to event changes.
 */
public interface EventObserver {
    void onEventChanged(EventNotification notification);
}
