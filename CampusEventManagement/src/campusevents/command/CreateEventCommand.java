package campusevents.command;

import campusevents.model.EventService;
import campusevents.model.OperationResult;
import campusevents.model.policy.RegistrationPolicy;

/**
 * Concrete Command: Creates a new campus event; undo removes the created event.
 */
public class CreateEventCommand implements EventCommand {
    private final EventService service;
    private final String eventId;
    private final String title;
    private final String date;
    private final int capacity;
    private final boolean waitlistAllowed;
    private final RegistrationPolicy policy;

    public CreateEventCommand(EventService service, String eventId, String title, String date,
                              int capacity, boolean waitlistAllowed, RegistrationPolicy policy) {
        this.service = service;
        this.eventId = eventId;
        this.title = title;
        this.date = date;
        this.capacity = capacity;
        this.waitlistAllowed = waitlistAllowed;
        this.policy = policy;
    }

    @Override
    public OperationResult execute() {
        return service.createEvent(eventId, title, date, capacity, waitlistAllowed, policy);
    }

    @Override
    public OperationResult undo() {
        boolean removed = service.removeEvent(eventId);
        return removed
                ? OperationResult.ok(String.format("Undid event creation: removed '%s' (%s).", title, eventId))
                : OperationResult.fail(String.format("Cannot undo: event '%s' no longer exists.", eventId));
    }

    @Override
    public String getDescription() {
        return String.format("CreateEvent(%s: %s, cap=%d)", eventId, title, capacity);
    }
}
