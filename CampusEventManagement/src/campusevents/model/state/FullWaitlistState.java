package campusevents.model.state;

import campusevents.model.CampusEvent;
import campusevents.model.OperationResult;
import campusevents.model.Participant;
import campusevents.model.Registration;
import campusevents.model.RegistrationStatus;

/**
 * Concrete State: Event is at full capacity.
 * Rejects new registrations if waitlist is disabled; otherwise queues eligible participants.
 * On cancellation of a confirmed seat, promotes the highest-priority waitlisted participant
 * or transitions back to OpenState if the waitlist is empty.
 */
public class FullWaitlistState implements EventState {
    @Override
    public String getStatusName() {
        return "FULL (WAITLIST)";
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
        if (!event.isWaitlistAllowed()) {
            return OperationResult.fail(String.format(
                    "Event '%s' is full and does not allow a waiting list.", event.getTitle()));
        }

        Registration waitlisted = event.addWaitlistRegistration(participant);
        return OperationResult.ok(
                String.format("Event '%s' is full. %s added to waiting list (%s).",
                        event.getTitle(), participant.getName(), waitlisted.getRegistrationId()),
                RegistrationStatus.WAITLISTED);
    }

    @Override
    public OperationResult cancel(CampusEvent event, String participantId) {
        Registration removedWaitlist = event.removeWaitlistRegistration(participantId);
        if (removedWaitlist != null) {
            removedWaitlist.setStatus(RegistrationStatus.CANCELLED);
            return OperationResult.ok(
                    String.format("Removed %s from waiting list for '%s'.",
                            removedWaitlist.getParticipant().getName(), event.getTitle()),
                    RegistrationStatus.CANCELLED);
        }

        Registration removedConfirmed = event.removeConfirmedRegistration(participantId);
        if (removedConfirmed == null) {
            return OperationResult.fail(String.format(
                    "Invalid cancellation: participant '%s' has no active registration in '%s'.",
                    participantId, event.getTitle()));
        }
        removedConfirmed.setStatus(RegistrationStatus.CANCELLED);

        Registration promoted = event.promoteNextFromWaitlist();
        if (promoted != null) {
            return OperationResult.okWithPromotion(
                    String.format("Cancelled %s in '%s'. Promoted %s from waiting list to CONFIRMED.",
                            removedConfirmed.getParticipant().getName(),
                            event.getTitle(),
                            promoted.getParticipant().getName()),
                    RegistrationStatus.CANCELLED,
                    promoted.getParticipant());
        }

        event.setState(new OpenState());
        return OperationResult.ok(
                String.format("Cancelled %s in '%s'. Seat released; event is now OPEN.",
                        removedConfirmed.getParticipant().getName(), event.getTitle()),
                RegistrationStatus.CANCELLED);
    }
}
