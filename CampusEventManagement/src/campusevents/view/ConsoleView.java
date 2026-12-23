package campusevents.view;

import campusevents.model.CampusEvent;
import campusevents.model.OperationResult;
import campusevents.model.Participant;
import campusevents.model.Registration;

import java.util.Collection;
import java.util.List;

/**
 * MVC View: Responsible solely for rendering menus, tables, notifications, and results to the console.
 */
public class ConsoleView {
    public void printHeader(String title) {
        System.out.println("\n======================================================================");
        System.out.println("  " + title);
        System.out.println("======================================================================");
    }

    public void printSection(String title) {
        System.out.println("\n--- " + title + " ---");
    }

    public void printMainMenu() {
        System.out.println("\n[Campus Event Management Menu]");
        System.out.println("  1. Run Reproducible Scenario B Demo (All 6 Patterns)");
        System.out.println("  2. View All Events");
        System.out.println("  3. Search Events");
        System.out.println("  4. Create New Event");
        System.out.println("  5. Register New Participant");
        System.out.println("  6. Register Participant for Event");
        System.out.println("  7. Cancel Registration");
        System.out.println("  8. Change Event Registration Policy (Strategy)");
        System.out.println("  9. Close Event (State -> CLOSED)");
        System.out.println(" 10. Undo Last Action (Command)");
        System.out.println(" 11. View Participant Notices & Audit Log (Observer)");
        System.out.println("  0. Exit");
        System.out.print("Select option: ");
    }

    public void printResult(OperationResult result) {
        String tag = result.isSuccess() ? "[OK]" : "[REJECTED]";
        System.out.println(tag + " " + result.getMessage());
    }

    public void printEvents(Collection<CampusEvent> events) {
        if (events.isEmpty()) {
            System.out.println("No events found.");
            return;
        }
        System.out.printf("%-8s | %-30s | %-10s | %-7s | %-9s | %-15s | %-35s%n",
                "ID", "Title", "Date", "Cap", "Available", "Status", "Policy");
        System.out.println("-".repeat(126));
        for (CampusEvent e : events) {
            System.out.printf("%-8s | %-30s | %-10s | %-7d | %-9d | %-15s | %-35s%n",
                    e.getId(),
                    truncate(e.getTitle(), 30),
                    e.getDate(),
                    e.getCapacity(),
                    e.getAvailableSeats(),
                    e.getRegistrationStatus(),
                    truncate(e.getPolicy().getPolicyName(), 35));
        }
    }

    public void printEventDetails(CampusEvent event) {
        if (event == null) {
            System.out.println("Event not found.");
            return;
        }
        System.out.printf("Event %s: %s (%s) | Status: %s | Seats: %d/%d | Waitlist: %s | Policy: %s%n",
                event.getId(), event.getTitle(), event.getDate(), event.getRegistrationStatus(),
                event.getAvailableSeats(), event.getCapacity(),
                event.isWaitlistAllowed() ? "Enabled" : "Disabled",
                event.getPolicy().getPolicyName());
        System.out.println("  Confirmed:");
        if (event.getConfirmedRegistrations().isEmpty()) {
            System.out.println("    (none)");
        } else {
            for (Registration r : event.getConfirmedRegistrations()) {
                System.out.println("    - " + r);
            }
        }
        System.out.println("  Waitlist:");
        if (event.getWaitlist().isEmpty()) {
            System.out.println("    (empty)");
        } else {
            for (Registration r : event.getWaitlist()) {
                System.out.println("    - " + r);
            }
        }
    }

    public void printParticipants(Collection<Participant> participants) {
        System.out.println("Registered Participants:");
        for (Participant p : participants) {
            System.out.println("  - " + p + " <" + p.getEmail() + ">");
        }
    }

    public void printLines(String label, List<String> lines) {
        printSection(label);
        if (lines.isEmpty()) {
            System.out.println("(none)");
            return;
        }
        for (String line : lines) {
            System.out.println("  " + line);
        }
    }

    public void printPrompt(String prompt) {
        System.out.print(prompt);
    }

    public void printMessage(String message) {
        System.out.println(message);
    }

    private String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}
