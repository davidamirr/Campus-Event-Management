package campusevents.model.policy;

import campusevents.model.CampusEvent;
import campusevents.model.Participant;

/**
 * Concrete Strategy: Allows all campus participants (students, staff, guests) on a FIFO basis.
 */
public class OpenRegistrationPolicy implements RegistrationPolicy {
    @Override
    public String getPolicyName() {
        return "Open Registration (All Roles, FIFO)";
    }

    @Override
    public boolean isEligible(CampusEvent event, Participant participant) {
        return participant != null;
    }

    @Override
    public String getRejectionReason(CampusEvent event, Participant participant) {
        return "Participant record is missing.";
    }

    @Override
    public int getWaitlistPriority(Participant participant) {
        return 1;
    }
}
