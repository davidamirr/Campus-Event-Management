package campusevents;

import campusevents.command.CommandInvoker;
import campusevents.controller.EventController;
import campusevents.facade.CampusEventFacade;
import campusevents.model.EventService;
import campusevents.model.observer.AuditLogObserver;
import campusevents.model.observer.ParticipantNotifier;
import campusevents.view.ConsoleView;

/**
 * Application entry point for CSE336s Scenario B — Campus Event Management.
 * Supports `--demo` for direct reproducible execution or interactive console mode.
 */
public class Main {
    public static void main(String[] args) {
        EventService eventService = new EventService();
        CommandInvoker commandInvoker = new CommandInvoker();
        ParticipantNotifier participantNotifier = new ParticipantNotifier();
        AuditLogObserver auditLogObserver = new AuditLogObserver();

        CampusEventFacade facade = new CampusEventFacade(
                eventService, commandInvoker, participantNotifier, auditLogObserver);
        ConsoleView view = new ConsoleView();
        EventController controller = new EventController(facade, view);

        controller.seedSampleData();

        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            controller.runReproducibleDemo();
        } else {
            controller.runReproducibleDemo();
            controller.runInteractive();
        }
    }
}
