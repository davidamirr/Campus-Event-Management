package campusevents.model.policy;

import campusevents.model.CampusEvent;
import campusevents.model.Participant;

/**
 * Strategy Pattern: Defines interchangeable registration eligibility and priority rules.
 */
public interface RegistrationPolicy {
    String getPolicyName();

    boolean isEligible(CampusEvent event, Participant participant);

    String getRejectionReason(CampusEvent event, Participant participant);

    /**
     * Lower rank indicates higher waitlist priority (e.g., 1 = highest, 3 = lowest).
     */
    int getWaitlistPriority(Participant participant);
}
