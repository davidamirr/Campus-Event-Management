package campusevents.command;

import campusevents.model.EventService;
import campusevents.model.OperationResult;

/**
 * Concrete Command: Registers a participant for an event; undo cancels that registration.
 */
public class RegisterParticipantCommand implements EventCommand {
    private final EventService service;
    private final String eventId;
    private final String participantId;

    public RegisterParticipantCommand(EventService service, String eventId, String participantId) {
        this.service = service;
        this.eventId = eventId;
        this.participantId = participantId;
    }

    @Override
    public OperationResult execute() {
        return service.registerForEvent(eventId, participantId);
    }

    @Override
    public OperationResult undo() {
        OperationResult cancelResult = service.cancelRegistration(eventId, participantId);
        if (cancelResult.isSuccess()) {
            return OperationResult.ok(String.format("Undid registration of %s in %s.", participantId, eventId));
        }
        return cancelResult;
    }

    @Override
    public String getDescription() {
        return String.format("Register(%s -> %s)", participantId, eventId);
    }
}
