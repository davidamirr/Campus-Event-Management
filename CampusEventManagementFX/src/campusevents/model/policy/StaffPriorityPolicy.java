package campusevents.model.policy;

import campusevents.model.CampusEvent;
import campusevents.model.Participant;
import campusevents.model.ParticipantRole;

/**
 * Concrete Strategy: Permits campus members (STAFF and STUDENT), blocks GUESTS,
 * and prioritizes STAFF over STUDENT on the waitlist when a seat opens.
 */
public class StaffPriorityPolicy implements RegistrationPolicy {
    @Override
    public String getPolicyName() {
        return "Staff Priority Policy (Campus Members Only)";
    }

    @Override
    public boolean isEligible(CampusEvent event, Participant participant) {
        return participant != null && participant.getRole() != ParticipantRole.GUEST;
    }

    @Override
    public String getRejectionReason(CampusEvent event, Participant participant) {
        return String.format("Policy '%s' rejects %s (%s): external GUEST participants are not eligible.",
                getPolicyName(), participant.getName(), participant.getRole());
    }

    @Override
    public int getWaitlistPriority(Participant participant) {
        return participant.getRole() == ParticipantRole.STAFF ? 1 : 2;
    }
}
