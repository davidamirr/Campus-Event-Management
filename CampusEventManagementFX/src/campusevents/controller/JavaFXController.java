package campusevents.controller;

import campusevents.facade.CampusEventFacade;
import campusevents.model.CampusEvent;
import campusevents.model.OperationResult;
import campusevents.model.ParticipantRole;
import campusevents.model.policy.OpenRegistrationPolicy;
import campusevents.model.policy.RegistrationPolicy;
import campusevents.model.policy.StaffPriorityPolicy;
import campusevents.model.policy.StudentOnlyPolicy;
import campusevents.view.JavaFXView;

import java.util.Collection;

/**
 * MVC Controller (JavaFX): Handles GUI events, delegates to CampusEventFacade,
 * and updates JavaFXView.
 */
public class JavaFXController {
    private final CampusEventFacade facade;
    private final JavaFXView view;

    public JavaFXController(CampusEventFacade facade, JavaFXView view) {
        this.facade = facade;
        this.view = view;
    }

    public void seedSampleData() {
        facade.registerParticipant("P01", "David Amir", "david.amir@campus.edu", ParticipantRole.STUDENT);
        facade.registerParticipant("P02", "Sara Hassan", "sara.hassan@campus.edu", ParticipantRole.STUDENT);
        facade.registerParticipant("P03", "Omar Khaled", "omar.khaled@campus.edu", ParticipantRole.STUDENT);
        facade.registerParticipant("P04", "Dr. Nadia Adel", "nadia.adel@campus.edu", ParticipantRole.STAFF);
        facade.registerParticipant("P05", "Karim Tarek", "karim.tarek@external.org", ParticipantRole.GUEST);

        facade.createEvent("EVT-01", "Software Design Patterns Seminar", "2026-12-10", 3, true,
                new OpenRegistrationPolicy());
        facade.createEvent("EVT-02", "Senior Capstone Hackathon", "2026-12-14", 2, true,
                new StudentOnlyPolicy());
        refresh(facade.listAllEvents());
    }

    public void onSearch(String keyword) {
        refresh(facade.searchEvents(keyword));
    }

    public void onCreateEvent(String id, String title, String date, String capText,
                              boolean waitlistAllowed, String policyName) {
        try {
            int capacity = Integer.parseInt(capText.trim());
            OperationResult result = facade.createEvent(
                    id, title, date, capacity, waitlistAllowed, resolvePolicy(policyName));
            view.showResult(result);
            refresh(facade.listAllEvents());
        } catch (IllegalArgumentException ex) {
            view.showError("Invalid event input: " + ex.getMessage());
        }
    }

    public void onRegisterParticipant(String id, String name, String email, ParticipantRole role) {
        try {
            OperationResult result = facade.registerParticipant(id, name, email, role);
            view.showResult(result);
            refresh(facade.listAllEvents());
        } catch (IllegalArgumentException ex) {
            view.showError("Invalid participant input: " + ex.getMessage());
        }
    }

    public void onRegisterForEvent(String eventId, String participantId) {
        if (eventId == null || participantId == null) {
            view.showError("Please select both an event and a participant.");
            return;
        }
        view.showResult(facade.registerForEvent(eventId, participantId));
        refresh(facade.listAllEvents());
    }

    public void onCancelRegistration(String eventId, String participantId) {
        if (eventId == null || participantId == null) {
            view.showError("Please select both an event and a participant.");
            return;
        }
        view.showResult(facade.cancelRegistration(eventId, participantId));
        refresh(facade.listAllEvents());
    }

    public void onChangePolicy(String eventId, String policyName) {
        if (eventId == null) {
            view.showError("Please select an event first.");
            return;
        }
        view.showResult(facade.changeEventPolicy(eventId, resolvePolicy(policyName)));
        refresh(facade.listAllEvents());
    }

    public void onCloseEvent(String eventId) {
        if (eventId == null) {
            view.showError("Please select an event first.");
            return;
        }
        view.showResult(facade.closeEvent(eventId));
        refresh(facade.listAllEvents());
    }

    public void onUndo() {
        view.showResult(facade.undoLastAction());
        refresh(facade.listAllEvents());
    }

    public void runReproducibleDemo() {
        facade.createEvent("DEMO-101", "AI & Design Patterns Workshop", "2026-12-15",
                2, true, new StudentOnlyPolicy());
        facade.createEvent("DEMO-102", "Faculty Briefing (No Waitlist)", "2026-12-16",
                1, false, new StaffPriorityPolicy());

        facade.registerForEvent("DEMO-101", "P04"); // Rejected by StudentOnlyPolicy
        facade.registerForEvent("DEMO-101", "P01"); // Confirmed (1/2)
        facade.registerForEvent("DEMO-101", "P02"); // Confirmed (2/2 -> FullWaitlistState)
        facade.registerForEvent("DEMO-101", "P01"); // Duplicate rejected

        facade.registerForEvent("DEMO-102", "P04"); // Confirmed (1/1)
        facade.registerForEvent("DEMO-102", "P01"); // Rejected (full, no waitlist)

        facade.changeEventPolicy("DEMO-101", new StaffPriorityPolicy());
        facade.registerForEvent("DEMO-101", "P05"); // Rejected (GUEST)
        facade.registerForEvent("DEMO-101", "P03"); // Waitlisted (STUDENT)
        facade.registerForEvent("DEMO-101", "P04"); // Waitlisted (STAFF, higher priority)

        facade.cancelRegistration("DEMO-101", "P01"); // Promotes P04 to CONFIRMED
        facade.cancelRegistration("DEMO-101", "P99"); // Invalid cancellation rejected

        facade.registerForEvent("DEMO-101", "P01"); // Waitlisted
        facade.undoLastAction();                    // Command undo
        OperationResult finalStep = facade.closeEvent("DEMO-101"); // State -> ClosedState
        facade.registerForEvent("DEMO-101", "P01"); // Rejected because CLOSED

        view.showResult(OperationResult.ok("Reproducible Scenario B Demo completed. " + finalStep.getMessage()));
        refresh(facade.listAllEvents());
    }

    private void refresh(Collection<CampusEvent> events) {
        view.refreshAll(
                events,
                facade.listAllParticipants(),
                facade.getParticipantNotices(),
                facade.getAuditLogs(),
                facade.getCommandLog());
    }

    private RegistrationPolicy resolvePolicy(String policyName) {
        if ("Student-Only".equals(policyName)) {
            return new StudentOnlyPolicy();
        }
        if ("Staff Priority".equals(policyName)) {
            return new StaffPriorityPolicy();
        }
        return new OpenRegistrationPolicy();
    }
}
