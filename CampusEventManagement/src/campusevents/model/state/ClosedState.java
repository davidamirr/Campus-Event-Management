package campusevents.model.state;

import campusevents.model.CampusEvent;
import campusevents.model.OperationResult;
import campusevents.model.Participant;

/**
 * Concrete State: Event registration is closed or cancelled; rejects all new registrations and cancellations.
 */
public class ClosedState implements EventState {
    @Override
    public String getStatusName() {
        return "CLOSED";
    }

    @Override
    public OperationResult register(CampusEvent event, Participant participant) {
        return OperationResult.fail(String.format(
                "Registration rejected: event '%s' (%s) is CLOSED.", event.getTitle(), event.getId()));
    }

    @Override
    public OperationResult cancel(CampusEvent event, String participantId) {
        return OperationResult.fail(String.format(
                "Cancellation rejected: event '%s' (%s) is CLOSED.", event.getTitle(), event.getId()));
    }
}
