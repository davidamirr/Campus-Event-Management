package campusevents.controller;

import campusevents.facade.CampusEventFacade;
import campusevents.model.CampusEvent;
import campusevents.model.ParticipantRole;
import campusevents.model.policy.OpenRegistrationPolicy;
import campusevents.model.policy.RegistrationPolicy;
import campusevents.model.policy.StaffPriorityPolicy;
import campusevents.model.policy.StudentOnlyPolicy;
import campusevents.view.ConsoleView;

import java.util.Scanner;

/**
 * MVC Controller: Handles user input, coordinates application workflows via CampusEventFacade,
 * and updates ConsoleView.
 */
public class EventController {
    private final CampusEventFacade facade;
    private final ConsoleView view;

    public EventController(CampusEventFacade facade, ConsoleView view) {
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
    }

    public void runInteractive() {
        Scanner scanner = new Scanner(System.in);
        view.printHeader("SMART CAMPUS SERVICES — SCENARIO B: CAMPUS EVENT MANAGEMENT");
        boolean running = true;
        while (running) {
            view.printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    runReproducibleDemo();
                    break;
                case "2":
                    view.printEvents(facade.listAllEvents());
                    break;
                case "3":
                    view.printPrompt("Enter search keyword (ID, title, or date): ");
                    view.printEvents(facade.searchEvents(scanner.nextLine()));
                    break;
                case "4":
                    handleCreateEvent(scanner);
                    break;
                case "5":
                    handleRegisterParticipant(scanner);
                    break;
                case "6":
                    handleRegisterForEvent(scanner);
                    break;
                case "7":
                    handleCancelRegistration(scanner);
                    break;
                case "8":
                    handleChangePolicy(scanner);
                    break;
                case "9":
                    view.printPrompt("Enter Event ID to close: ");
                    view.printResult(facade.closeEvent(scanner.nextLine().trim()));
                    break;
                case "10":
                    view.printResult(facade.undoLastAction());
                    break;
                case "11":
                    view.printLines("Participant Notices (Observer)", facade.getParticipantNotices());
                    view.printLines("System Audit Log (Observer)", facade.getAuditLogs());
                    break;
                case "0":
                    running = false;
                    view.printMessage("Exiting Campus Event Management System.");
                    break;
                default:
                    view.printMessage("Invalid option. Please enter 0-11.");
                    break;
            }
        }
    }

    /**
     * Reproducible Scenario B demonstration exercising all 6 design patterns:
     * MVC, Strategy, Observer, State, Command, and Facade.
     */
    public void runReproducibleDemo() {
        view.printHeader("REPRODUCIBLE SCENARIO B DEMONSTRATION (ALL 6 PATTERNS)");

        view.printSection("Step 1: Create Limited-Capacity Events (Facade + Command + State=OPEN)");
        view.printResult(facade.createEvent("DEMO-101", "AI & Design Patterns Workshop", "2026-12-15",
                2, true, new StudentOnlyPolicy()));
        view.printResult(facade.createEvent("DEMO-102", "Faculty Briefing (No Waitlist)", "2026-12-16",
                1, false, new StaffPriorityPolicy()));

        view.printSection("Step 2: Register Participants & Test Policy 1 (Strategy: StudentOnlyPolicy)");
        view.printResult(facade.registerForEvent("DEMO-101", "P04")); // STAFF rejected by StudentOnlyPolicy
        view.printResult(facade.registerForEvent("DEMO-101", "P01")); // STUDENT confirmed (1/2)
        view.printResult(facade.registerForEvent("DEMO-101", "P02")); // STUDENT confirmed (2/2 -> FULL)

        view.printSection("Step 3: Reject Duplicate Registration & Full-Event Without Waitlist");
        view.printResult(facade.registerForEvent("DEMO-101", "P01")); // Duplicate rejected
        view.printResult(facade.registerForEvent("DEMO-102", "P04")); // Fills DEMO-102 (1/1)
        view.printResult(facade.registerForEvent("DEMO-102", "P01")); // Full without waitlist rejected

        view.printSection("Step 4: Switch Policy at Runtime (Strategy -> StaffPriorityPolicy) & Queue Waitlist");
        view.printResult(facade.changeEventPolicy("DEMO-101", new StaffPriorityPolicy()));
        view.printResult(facade.registerForEvent("DEMO-101", "P05")); // GUEST rejected by StaffPriorityPolicy
        view.printResult(facade.registerForEvent("DEMO-101", "P03")); // STUDENT waitlisted
        view.printResult(facade.registerForEvent("DEMO-101", "P04")); // STAFF waitlisted with higher priority

        view.printSection("Step 5: Cancel Confirmed Seat -> Automatic Waitlist Promotion (State: FullWaitlistState)");
        view.printResult(facade.cancelRegistration("DEMO-101", "P01")); // P04 (STAFF) promoted over P03
        view.printResult(facade.cancelRegistration("DEMO-101", "P99")); // Invalid cancellation rejected

        view.printSection("Step 6: Command Undo & Event Closure (Command + State: ClosedState)");
        view.printResult(facade.registerForEvent("DEMO-101", "P01")); // P01 waitlisted
        view.printResult(facade.undoLastAction());                    // Undo P01 waitlist command
        view.printResult(facade.closeEvent("DEMO-101"));              // State -> ClosedState
        view.printResult(facade.registerForEvent("DEMO-101", "P01")); // Rejected because CLOSED

        view.printSection("Step 7: Updated Event State, Observer Notices & Audit Log");
        view.printEventDetails(facade.getEvent("DEMO-101"));
        view.printEvents(facade.listAllEvents());
        view.printLines("Participant Notices (Observer 1)", facade.getParticipantNotices());
        view.printLines("Activity / Audit Log (Observer 2)", facade.getAuditLogs());
        view.printLines("Command Execution History (CommandInvoker)", facade.getCommandLog());
    }

    private void handleCreateEvent(Scanner scanner) {
        try {
            view.printPrompt("Event ID: ");
            String id = scanner.nextLine().trim();
            view.printPrompt("Title: ");
            String title = scanner.nextLine().trim();
            view.printPrompt("Date (YYYY-MM-DD): ");
            String date = scanner.nextLine().trim();
            view.printPrompt("Capacity: ");
            int capacity = Integer.parseInt(scanner.nextLine().trim());
            view.printPrompt("Allow waitlist? (true/false): ");
            boolean waitlist = Boolean.parseBoolean(scanner.nextLine().trim());
            RegistrationPolicy policy = promptPolicy(scanner);
            view.printResult(facade.createEvent(id, title, date, capacity, waitlist, policy));
        } catch (IllegalArgumentException ex) {
            view.printMessage("[REJECTED] Invalid input: " + ex.getMessage());
        }
    }

    private void handleRegisterParticipant(Scanner scanner) {
        try {
            view.printPrompt("Participant ID: ");
            String id = scanner.nextLine().trim();
            view.printPrompt("Name: ");
            String name = scanner.nextLine().trim();
            view.printPrompt("Email: ");
            String email = scanner.nextLine().trim();
            view.printPrompt("Role (STUDENT / STAFF / GUEST): ");
            ParticipantRole role = ParticipantRole.valueOf(scanner.nextLine().trim().toUpperCase());
            view.printResult(facade.registerParticipant(id, name, email, role));
        } catch (IllegalArgumentException ex) {
            view.printMessage("[REJECTED] Invalid participant data: " + ex.getMessage());
        }
    }

    private void handleRegisterForEvent(Scanner scanner) {
        view.printParticipants(facade.listAllParticipants());
        view.printPrompt("Event ID: ");
        String eventId = scanner.nextLine().trim();
        view.printPrompt("Participant ID: ");
        String participantId = scanner.nextLine().trim();
        view.printResult(facade.registerForEvent(eventId, participantId));
    }

    private void handleCancelRegistration(Scanner scanner) {
        view.printPrompt("Event ID: ");
        String eventId = scanner.nextLine().trim();
        view.printPrompt("Participant ID: ");
        String participantId = scanner.nextLine().trim();
        view.printResult(facade.cancelRegistration(eventId, participantId));
    }

    private void handleChangePolicy(Scanner scanner) {
        view.printPrompt("Event ID: ");
        String eventId = scanner.nextLine().trim();
        RegistrationPolicy policy = promptPolicy(scanner);
        view.printResult(facade.changeEventPolicy(eventId, policy));
    }

    private RegistrationPolicy promptPolicy(Scanner scanner) {
        view.printMessage("Select Policy: 1=Open Registration, 2=Student-Only, 3=Staff Priority");
        view.printPrompt("Policy choice: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "2":
                return new StudentOnlyPolicy();
            case "3":
                return new StaffPriorityPolicy();
            default:
                return new OpenRegistrationPolicy();
        }
    }
}
