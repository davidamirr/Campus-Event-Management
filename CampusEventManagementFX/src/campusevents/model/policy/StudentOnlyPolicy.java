package campusevents.model.policy;

import campusevents.model.CampusEvent;
import campusevents.model.Participant;
import campusevents.model.ParticipantRole;

/**
 * Concrete Strategy: Restricts event registration to STUDENT participants only.
 */
public class StudentOnlyPolicy implements RegistrationPolicy {
    @Override
    public String getPolicyName() {
        return "Student-Only Eligibility Policy";
    }

    @Override
    public boolean isEligible(CampusEvent event, Participant participant) {
        return participant != null && participant.getRole() == ParticipantRole.STUDENT;
    }

    @Override
    public String getRejectionReason(CampusEvent event, Participant participant) {
        return String.format("Policy '%s' rejects %s (%s): only STUDENT participants are eligible.",
                getPolicyName(), participant.getName(), participant.getRole());
    }

    @Override
    public int getWaitlistPriority(Participant participant) {
        return 1;
    }
}
