package campusevents;

import campusevents.command.CommandInvoker;
import campusevents.controller.JavaFXController;
import campusevents.facade.CampusEventFacade;
import campusevents.model.EventService;
import campusevents.model.observer.AuditLogObserver;
import campusevents.model.observer.ParticipantNotifier;
import campusevents.view.JavaFXView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX Application entry point for CSE336s Scenario B — Campus Event Management.
 */
public class MainFX extends Application {
    @Override
    public void start(Stage primaryStage) {
        EventService eventService = new EventService();
        CommandInvoker commandInvoker = new CommandInvoker();
        ParticipantNotifier participantNotifier = new ParticipantNotifier();
        AuditLogObserver auditLogObserver = new AuditLogObserver();

        CampusEventFacade facade = new CampusEventFacade(
                eventService, commandInvoker, participantNotifier, auditLogObserver);
        JavaFXView view = new JavaFXView();
        JavaFXController controller = new JavaFXController(facade, view);
        view.setController(controller);

        controller.seedSampleData();

        Scene scene = new Scene(view.getRoot(), 1180, 740);
        primaryStage.setTitle("CSE336s Scenario B — Campus Event Management (JavaFX)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
