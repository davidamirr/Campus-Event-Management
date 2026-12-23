package campusevents.model.state;

import campusevents.model.CampusEvent;
import campusevents.model.OperationResult;
import campusevents.model.Participant;

/**
 * State Pattern: Encapsulates event lifecycle behavior across Open, Full/Waitlist, and Closed states.
 */
public interface EventState {
    String getStatusName();

    OperationResult register(CampusEvent event, Participant participant);

    OperationResult cancel(CampusEvent event, String participantId);
}
