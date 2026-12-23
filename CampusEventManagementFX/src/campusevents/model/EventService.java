package campusevents.model;

import campusevents.model.observer.EventNotification;
import campusevents.model.observer.EventNotification.NotificationType;
import campusevents.model.observer.EventObserver;
import campusevents.model.observer.EventSubject;
import campusevents.model.policy.RegistrationPolicy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MVC Model Service & Observer ConcreteSubject:
 * Manages campus events, participants, registrations, and broadcasts changes to observers.
 */
public class EventService implements EventSubject {
    private final Map<String, CampusEvent> events = new LinkedHashMap<>();
    private final Map<String, Participant> participants = new LinkedHashMap<>();
    private final List<EventObserver> observers = new ArrayList<>();

    @Override
    public void addObserver(EventObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(EventObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(EventNotification notification) {
        for (EventObserver observer : observers) {
            observer.onEventChanged(notification);
        }
    }

    public OperationResult createEvent(String id, String title, String date, int capacity,
                                       boolean waitlistAllowed, RegistrationPolicy policy) {
        if (events.containsKey(id)) {
            return OperationResult.fail(String.format("Event ID '%s' already exists.", id));
        }
        CampusEvent event = new CampusEvent(id, title, date, capacity, waitlistAllowed, policy);
        events.put(event.getId(), event);
        notifyObservers(new EventNotification(
                NotificationType.EVENT_CREATED,
                event.getId(),
                event.getTitle(),
                null,
                String.format("Created event on %s with capacity %d (%s)",
                        event.getDate(), event.getCapacity(), event.getPolicy().getPolicyName()),
                event.getAvailableSeats()));
        return OperationResult.ok(String.format("Created event '%s' (%s).", event.getTitle(), event.getId()));
    }

    public boolean removeEvent(String eventId) {
        return events.remove(eventId) != null;
    }

    public OperationResult registerParticipantRecord(Participant participant) {
        if (participants.containsKey(participant.getId())) {
            return OperationResult.fail(String.format("Participant ID '%s' already exists.", participant.getId()));
        }
        participants.put(participant.getId(), participant);
        return OperationResult.ok(String.format("Registered participant: %s.", participant));
    }

    public OperationResult registerForEvent(String eventId, String participantId) {
        CampusEvent event = events.get(eventId);
        if (event == null) {
            return OperationResult.fail(String.format("Event '%s' not found.", eventId));
        }
        Participant participant = participants.get(participantId);
        if (participant == null) {
            return OperationResult.fail(String.format("Participant '%s' not found.", participantId));
        }

        OperationResult result = event.register(participant);
        if (result.isSuccess()) {
            NotificationType type = result.getResultingStatus() == RegistrationStatus.WAITLISTED
                    ? NotificationType.WAITLIST_ADDED
                    : NotificationType.REGISTRATION_CONFIRMED;
            notifyObservers(new EventNotification(
                    type,
                    event.getId(),
                    event.getTitle(),
                    participant.getId(),
                    result.getMessage(),
                    event.getAvailableSeats()));
        } else {
            notifyObservers(new EventNotification(
                    NotificationType.OPERATION_REJECTED,
                    event.getId(),
                    event.getTitle(),
                    participant.getId(),
                    result.getMessage(),
                    event.getAvailableSeats()));
        }
        return result;
    }

    public OperationResult cancelRegistration(String eventId, String participantId) {
        CampusEvent event = events.get(eventId);
        if (event == null) {
            return OperationResult.fail(String.format("Event '%s' not found.", eventId));
        }

        OperationResult result = event.cancel(participantId);
        if (result.isSuccess()) {
            notifyObservers(new EventNotification(
                    NotificationType.REGISTRATION_CANCELLED,
                    event.getId(),
                    event.getTitle(),
                    participantId,
                    result.getMessage(),
                    event.getAvailableSeats()));

            if (result.getPromotedParticipant() != null) {
                Participant promoted = result.getPromotedParticipant();
                notifyObservers(new EventNotification(
                        NotificationType.WAITLIST_PROMOTED,
                        event.getId(),
                        event.getTitle(),
                        promoted.getId(),
                        String.format("Promoted %s from waiting list to CONFIRMED.", promoted.getName()),
                        event.getAvailableSeats()));
            }
        } else {
            notifyObservers(new EventNotification(
                    NotificationType.OPERATION_REJECTED,
                    event.getId(),
                    event.getTitle(),
                    participantId,
                    result.getMessage(),
                    event.getAvailableSeats()));
        }
        return result;
    }

    public OperationResult changeEventPolicy(String eventId, RegistrationPolicy newPolicy) {
        CampusEvent event = events.get(eventId);
        if (event == null) {
            return OperationResult.fail(String.format("Event '%s' not found.", eventId));
        }
        event.setPolicy(newPolicy);
        notifyObservers(new EventNotification(
                NotificationType.POLICY_CHANGED,
                event.getId(),
                event.getTitle(),
                null,
                String.format("Registration policy changed to '%s'.", newPolicy.getPolicyName()),
                event.getAvailableSeats()));
        return OperationResult.ok(String.format("Policy for '%s' updated to %s.",
                event.getTitle(), newPolicy.getPolicyName()));
    }

    public OperationResult closeEvent(String eventId) {
        CampusEvent event = events.get(eventId);
        if (event == null) {
            return OperationResult.fail(String.format("Event '%s' not found.", eventId));
        }
        event.close();
        notifyObservers(new EventNotification(
                NotificationType.EVENT_CLOSED,
                event.getId(),
                event.getTitle(),
                null,
                "Event registration is now CLOSED.",
                event.getAvailableSeats()));
        return OperationResult.ok(String.format("Event '%s' (%s) is now CLOSED.", event.getTitle(), event.getId()));
    }

    public CampusEvent getEvent(String eventId) {
        return events.get(eventId);
    }

    public Participant getParticipant(String participantId) {
        return participants.get(participantId);
    }

    public Collection<CampusEvent> getAllEvents() {
        return Collections.unmodifiableCollection(events.values());
    }

    public Collection<Participant> getAllParticipants() {
        return Collections.unmodifiableCollection(participants.values());
    }

    public List<CampusEvent> searchEvents(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        List<CampusEvent> matches = new ArrayList<>();
        for (CampusEvent event : events.values()) {
            if (q.isEmpty()
                    || event.getId().toLowerCase().contains(q)
                    || event.getTitle().toLowerCase().contains(q)
                    || event.getDate().toLowerCase().contains(q)) {
                matches.add(event);
            }
        }
        return matches;
    }
}
