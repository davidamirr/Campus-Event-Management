package campusevents.facade;

import campusevents.command.CancelRegistrationCommand;
import campusevents.command.CommandInvoker;
import campusevents.command.CreateEventCommand;
import campusevents.command.RegisterParticipantCommand;
import campusevents.model.CampusEvent;
import campusevents.model.EventService;
import campusevents.model.OperationResult;
import campusevents.model.Participant;
import campusevents.model.ParticipantRole;
import campusevents.model.observer.AuditLogObserver;
import campusevents.model.observer.ParticipantNotifier;
import campusevents.model.policy.RegistrationPolicy;

import java.util.Collection;
import java.util.List;

/**
 * Facade Pattern: Provides a unified, simplified interface over EventService,
 * CommandInvoker, and Observer components for the MVC Controller.
 */
public class CampusEventFacade {
    private final EventService eventService;
    private final CommandInvoker commandInvoker;
    private final ParticipantNotifier participantNotifier;
    private final AuditLogObserver auditLogObserver;

    public CampusEventFacade(EventService eventService, CommandInvoker commandInvoker,
                             ParticipantNotifier participantNotifier, AuditLogObserver auditLogObserver) {
        this.eventService = eventService;
        this.commandInvoker = commandInvoker;
        this.participantNotifier = participantNotifier;
        this.auditLogObserver = auditLogObserver;
        this.eventService.addObserver(participantNotifier);
        this.eventService.addObserver(auditLogObserver);
    }

    public OperationResult createEvent(String id, String title, String date, int capacity,
                                       boolean waitlistAllowed, RegistrationPolicy policy) {
        return commandInvoker.executeCommand(
                new CreateEventCommand(eventService, id, title, date, capacity, waitlistAllowed, policy));
    }

    public OperationResult registerParticipant(String id, String name, String email, ParticipantRole role) {
        return eventService.registerParticipantRecord(new Participant(id, name, email, role));
    }

    public OperationResult registerForEvent(String eventId, String participantId) {
        return commandInvoker.executeCommand(
                new RegisterParticipantCommand(eventService, eventId, participantId));
    }

    public OperationResult cancelRegistration(String eventId, String participantId) {
        return commandInvoker.executeCommand(
                new CancelRegistrationCommand(eventService, eventId, participantId));
    }

    public OperationResult changeEventPolicy(String eventId, RegistrationPolicy policy) {
        return eventService.changeEventPolicy(eventId, policy);
    }

    public OperationResult closeEvent(String eventId) {
        return eventService.closeEvent(eventId);
    }

    public OperationResult undoLastAction() {
        return commandInvoker.undoLastCommand();
    }

    public Collection<CampusEvent> listAllEvents() {
        return eventService.getAllEvents();
    }

    public List<CampusEvent> searchEvents(String keyword) {
        return eventService.searchEvents(keyword);
    }

    public CampusEvent getEvent(String eventId) {
        return eventService.getEvent(eventId);
    }

    public Collection<Participant> listAllParticipants() {
        return eventService.getAllParticipants();
    }

    public List<String> getParticipantNotices() {
        return participantNotifier.getNotices();
    }

    public List<String> getAuditLogs() {
        return auditLogObserver.getAuditEntries();
    }

    public List<String> getCommandLog() {
        return commandInvoker.getCommandLog();
    }
}
