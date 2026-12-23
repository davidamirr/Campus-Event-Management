package campusevents.model.state;

import campusevents.model.CampusEvent;
import campusevents.model.OperationResult;
import campusevents.model.Participant;
import campusevents.model.Registration;
import campusevents.model.RegistrationStatus;

/**
 * Concrete State: Seats are available; eligible participants are confirmed immediately.
 * Transitions CampusEvent to FullWaitlistState when capacity is reached.
 */
public class OpenState implements EventState {
    @Override
    public String getStatusName() {
        return "OPEN";
    }

    @Override
    public OperationResult register(CampusEvent event, Participant participant) {
        if (!event.getPolicy().isEligible(event, participant)) {
            return OperationResult.fail(event.getPolicy().getRejectionReason(event, participant));
        }
        if (event.hasParticipant(participant.getId())) {
            return OperationResult.fail(String.format(
                    "Duplicate registration rejected: %s is already registered or waitlisted for '%s'.",
                    participant.getName(), event.getTitle()));
        }

        Registration registration = event.addConfirmedRegistration(participant);
        if (event.getAvailableSeats() == 0) {
            event.setState(new FullWaitlistState());
        }
        return OperationResult.ok(
                String.format("Confirmed registration (%s) for %s in '%s'.",
                        registration.getRegistrationId(), participant.getName(), event.getTitle()),
                RegistrationStatus.CONFIRMED);
    }

    @Override
    public OperationResult cancel(CampusEvent event, String participantId) {
        Registration removed = event.removeConfirmedRegistration(participantId);
        if (removed == null) {
            return OperationResult.fail(String.format(
                    "Invalid cancellation: participant '%s' has no active registration in '%s'.",
                    participantId, event.getTitle()));
        }
        removed.setStatus(RegistrationStatus.CANCELLED);
        return OperationResult.ok(
                String.format("Cancelled registration for %s in '%s'. Seat released.",
                        removed.getParticipant().getName(), event.getTitle()),
                RegistrationStatus.CANCELLED);
    }
}
