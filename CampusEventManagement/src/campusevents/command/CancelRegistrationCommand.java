package campusevents.command;

import campusevents.model.EventService;
import campusevents.model.OperationResult;

/**
 * Concrete Command: Cancels a participant's registration; undo attempts to re-register the participant.
 */
public class CancelRegistrationCommand implements EventCommand {
    private final EventService service;
    private final String eventId;
    private final String participantId;

    public CancelRegistrationCommand(EventService service, String eventId, String participantId) {
        this.service = service;
        this.eventId = eventId;
        this.participantId = participantId;
    }

    @Override
    public OperationResult execute() {
        return service.cancelRegistration(eventId, participantId);
    }

    @Override
    public OperationResult undo() {
        OperationResult reRegister = service.registerForEvent(eventId, participantId);
        if (reRegister.isSuccess()) {
            return OperationResult.ok(String.format("Undid cancellation: re-registered %s in %s (%s).",
                    participantId, eventId, reRegister.getResultingStatus()));
        }
        return reRegister;
    }

    @Override
    public String getDescription() {
        return String.format("Cancel(%s from %s)", participantId, eventId);
    }
}
