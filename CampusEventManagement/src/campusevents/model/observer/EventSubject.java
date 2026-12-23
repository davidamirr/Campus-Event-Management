package campusevents.model.observer;

/**
 * Observer Pattern: Subject interface for registering and notifying observers.
 */
public interface EventSubject {
    void addObserver(EventObserver observer);

    void removeObserver(EventObserver observer);

    void notifyObservers(EventNotification notification);
}
