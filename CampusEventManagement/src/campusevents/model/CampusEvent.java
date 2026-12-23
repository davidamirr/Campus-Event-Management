package campusevents.model;

import campusevents.model.policy.OpenRegistrationPolicy;
import campusevents.model.policy.RegistrationPolicy;
import campusevents.model.state.ClosedState;
import campusevents.model.state.EventState;
import campusevents.model.state.FullWaitlistState;
import campusevents.model.state.OpenState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Core Domain Entity representing a campus event.
 * Acts as Context for both the State pattern (EventState) and Strategy pattern (RegistrationPolicy).
 */
public class CampusEvent {
    private final String id;
    private final String title;
    private final String date;
    private final int capacity;
    private final boolean waitlistAllowed;

    private final List<Registration> confirmedRegistrations = new ArrayList<>();
    private final List<Registration> waitlist = new ArrayList<>();

    private EventState state;
    private RegistrationPolicy policy;
    private int registrationSequence = 1;

    public CampusEvent(String id, String title, String date, int capacity, boolean waitlistAllowed,
                       RegistrationPolicy policy) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Event ID cannot be blank.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event title cannot be blank.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Event capacity must be positive.");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.date = date == null ? "TBD" : date.trim();
        this.capacity = capacity;
        this.waitlistAllowed = waitlistAllowed;
        this.policy = policy != null ? policy : new OpenRegistrationPolicy();
        this.state = new OpenState();
    }

    public OperationResult register(Participant participant) {
        return state.register(this, participant);
    }

    public OperationResult cancel(String participantId) {
        return state.cancel(this, participantId);
    }

    public void close() {
        this.state = new ClosedState();
    }

    public boolean isClosed() {
        return state instanceof ClosedState;
    }

    public Registration addConfirmedRegistration(Participant participant) {
        String regId = String.format("%s-R%03d", id, registrationSequence++);
        Registration reg = new Registration(regId, id, participant, RegistrationStatus.CONFIRMED);
        confirmedRegistrations.add(reg);
        return reg;
    }

    public Registration addWaitlistRegistration(Participant participant) {
        String regId = String.format("%s-W%03d", id, registrationSequence++);
        Registration reg = new Registration(regId, id, participant, RegistrationStatus.WAITLISTED);
        int newPriority = policy.getWaitlistPriority(participant);
        int insertIndex = waitlist.size();
        for (int i = 0; i < waitlist.size(); i++) {
            int existingPriority = policy.getWaitlistPriority(waitlist.get(i).getParticipant());
            if (newPriority < existingPriority) {
                insertIndex = i;
                break;
            }
        }
        waitlist.add(insertIndex, reg);
        return reg;
    }

    public Registration removeConfirmedRegistration(String participantId) {
        Iterator<Registration> it = confirmedRegistrations.iterator();
        while (it.hasNext()) {
            Registration reg = it.next();
            if (reg.getParticipant().getId().equalsIgnoreCase(participantId)) {
                it.remove();
                return reg;
            }
        }
        return null;
    }

    public Registration removeWaitlistRegistration(String participantId) {
        Iterator<Registration> it = waitlist.iterator();
        while (it.hasNext()) {
            Registration reg = it.next();
            if (reg.getParticipant().getId().equalsIgnoreCase(participantId)) {
                it.remove();
                return reg;
            }
        }
        return null;
    }

    public Registration promoteNextFromWaitlist() {
        if (waitlist.isEmpty() || confirmedRegistrations.size() >= capacity) {
            return null;
        }
        Registration next = waitlist.remove(0);
        next.setStatus(RegistrationStatus.CONFIRMED);
        confirmedRegistrations.add(next);
        if (confirmedRegistrations.size() >= capacity) {
            this.state = new FullWaitlistState();
        }
        return next;
    }

    public boolean hasParticipant(String participantId) {
        for (Registration r : confirmedRegistrations) {
            if (r.getParticipant().getId().equalsIgnoreCase(participantId)) {
                return true;
            }
        }
        for (Registration r : waitlist) {
            if (r.getParticipant().getId().equalsIgnoreCase(participantId)) {
                return true;
            }
        }
        return false;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableSeats() {
        return Math.max(0, capacity - confirmedRegistrations.size());
    }

    public boolean isWaitlistAllowed() {
        return waitlistAllowed;
    }

    public String getRegistrationStatus() {
        return state.getStatusName();
    }

    public EventState getState() {
        return state;
    }

    public void setState(EventState state) {
        this.state = Objects.requireNonNull(state);
    }

    public RegistrationPolicy getPolicy() {
        return policy;
    }

    public void setPolicy(RegistrationPolicy policy) {
        this.policy = Objects.requireNonNull(policy);
    }

    public List<Registration> getConfirmedRegistrations() {
        return Collections.unmodifiableList(confirmedRegistrations);
    }

    public List<Registration> getWaitlist() {
        return Collections.unmodifiableList(waitlist);
    }
}
