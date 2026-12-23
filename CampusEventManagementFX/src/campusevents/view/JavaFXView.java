package campusevents.view;

import campusevents.controller.JavaFXController;
import campusevents.model.CampusEvent;
import campusevents.model.OperationResult;
import campusevents.model.Participant;
import campusevents.model.ParticipantRole;
import campusevents.model.Registration;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Collection;
import java.util.List;

/**
 * MVC View (JavaFX): Renders the Campus Event Management desktop interface,
 * binding domain state to tables, lists, and observer tabs without business logic.
 */
public class JavaFXView {
    private final BorderPane root = new BorderPane();

    private final TableView<CampusEvent> eventsTable = new TableView<>();
    private final ObservableList<CampusEvent> eventsData = FXCollections.observableArrayList();

    private final ComboBox<String> participantSelector = new ComboBox<>();
    private final ComboBox<String> policySelector = new ComboBox<>();
    private final TextField searchField = new TextField();

    private final ListView<String> confirmedList = new ListView<>();
    private final ListView<String> waitlistView = new ListView<>();
    private final ListView<String> noticesList = new ListView<>();
    private final ListView<String> auditList = new ListView<>();
    private final ListView<String> commandLogList = new ListView<>();

    private final Label statusLabel = new Label("Ready. Select an action or run the Scenario B demo.");
    private final Label selectedEventHeader = new Label("Select an event to inspect registrations and waitlist.");

    // Quick-create event fields
    private final TextField newEventIdField = new TextField();
    private final TextField newEventTitleField = new TextField();
    private final TextField newEventDateField = new TextField();
    private final TextField newEventCapField = new TextField();
    private final CheckBox newEventWaitlistBox = new CheckBox("Allow Waitlist");
    private final ComboBox<String> newEventPolicyBox = new ComboBox<>();

    // Quick-register participant fields
    private final TextField newPartIdField = new TextField();
    private final TextField newPartNameField = new TextField();
    private final TextField newPartEmailField = new TextField();
    private final ComboBox<ParticipantRole> newPartRoleBox = new ComboBox<>();

    private JavaFXController controller;

    public void setController(JavaFXController controller) {
        this.controller = controller;
        buildUI();
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {
        root.setPadding(new Insets(12));

        // Top Bar: Title + Search + Demo + Undo
        Label titleLabel = new Label("Smart Campus Services — Scenario B: Campus Event Management (JavaFX)");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        searchField.setPromptText("Search events (ID, title, date)...");
        searchField.setPrefWidth(240);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (controller != null) {
                controller.onSearch(newVal);
            }
        });

        Button demoBtn = new Button("Run Reproducible Demo (All 6 Patterns)");
        demoBtn.setStyle("-fx-font-weight: bold;");
        demoBtn.setOnAction(e -> controller.runReproducibleDemo());

        Button undoBtn = new Button("Undo Last Command");
        undoBtn.setOnAction(e -> controller.onUndo());

        HBox topControls = new HBox(10, searchField, demoBtn, undoBtn);
        topControls.setAlignment(Pos.CENTER_LEFT);

        VBox topBox = new VBox(8, titleLabel, topControls);
        topBox.setPadding(new Insets(0, 0, 10, 0));
        root.setTop(topBox);

        // Center: Events Table (Left) + Event Details & Actions (Right)
        configureEventsTable();
        VBox leftPane = new VBox(8, new Label("Campus Events"), eventsTable, buildFormsPane());
        VBox.setVgrow(eventsTable, Priority.ALWAYS);

        VBox rightPane = buildRightDetailsPane();
        SplitPane splitPane = new SplitPane(leftPane, rightPane);
        splitPane.setDividerPositions(0.58);
        root.setCenter(splitPane);

        // Bottom: Status Banner
        statusLabel.setPadding(new Insets(8, 10, 4, 10));
        statusLabel.setStyle("-fx-background-color: #f3f4f6; -fx-border-color: #d1d5db; -fx-font-weight: bold;");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        root.setBottom(statusLabel);
    }

    @SuppressWarnings("unchecked")
    private void configureEventsTable() {
        TableColumn<CampusEvent, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<CampusEvent, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        titleCol.setPrefWidth(210);

        TableColumn<CampusEvent, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate()));
        dateCol.setPrefWidth(95);

        TableColumn<CampusEvent, Number> capCol = new TableColumn<>("Cap");
        capCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapacity()));
        capCol.setPrefWidth(50);

        TableColumn<CampusEvent, Number> availCol = new TableColumn<>("Avail");
        availCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAvailableSeats()));
        availCol.setPrefWidth(55);

        TableColumn<CampusEvent, String> statusCol = new TableColumn<>("Status (State)");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRegistrationStatus()));
        statusCol.setPrefWidth(120);

        TableColumn<CampusEvent, String> policyCol = new TableColumn<>("Policy (Strategy)");
        policyCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPolicy().getPolicyName()));
        policyCol.setPrefWidth(210);

        eventsTable.getColumns().addAll(idCol, titleCol, dateCol, capCol, availCol, statusCol, policyCol);
        eventsTable.setItems(eventsData);
        eventsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            updateSelectedEventDetails(selected);
        });
    }

    private VBox buildFormsPane() {
        // Create Event form
        newEventIdField.setPromptText("ID (e.g. EVT-03)");
        newEventIdField.setPrefWidth(100);
        newEventTitleField.setPromptText("Event Title");
        newEventTitleField.setPrefWidth(160);
        newEventDateField.setPromptText("YYYY-MM-DD");
        newEventDateField.setPrefWidth(100);
        newEventCapField.setPromptText("Cap");
        newEventCapField.setPrefWidth(55);
        newEventWaitlistBox.setSelected(true);
        newEventPolicyBox.setItems(FXCollections.observableArrayList(
                "Open Registration", "Student-Only", "Staff Priority"));
        newEventPolicyBox.getSelectionModel().selectFirst();

        Button createEventBtn = new Button("Create Event");
        createEventBtn.setOnAction(e -> controller.onCreateEvent(
                newEventIdField.getText(), newEventTitleField.getText(),
                newEventDateField.getText(), newEventCapField.getText(),
                newEventWaitlistBox.isSelected(), newEventPolicyBox.getValue()));

        HBox eventRow = new HBox(6, newEventIdField, newEventTitleField, newEventDateField,
                newEventCapField, newEventWaitlistBox, newEventPolicyBox, createEventBtn);
        eventRow.setAlignment(Pos.CENTER_LEFT);

        // Register Participant form
        newPartIdField.setPromptText("ID (e.g. P06)");
        newPartIdField.setPrefWidth(90);
        newPartNameField.setPromptText("Full Name");
        newPartNameField.setPrefWidth(150);
        newPartEmailField.setPromptText("Email");
        newPartEmailField.setPrefWidth(160);
        newPartRoleBox.setItems(FXCollections.observableArrayList(ParticipantRole.values()));
        newPartRoleBox.getSelectionModel().select(ParticipantRole.STUDENT);

        Button addPartBtn = new Button("Add Participant");
        addPartBtn.setOnAction(e -> controller.onRegisterParticipant(
                newPartIdField.getText(), newPartNameField.getText(),
                newPartEmailField.getText(), newPartRoleBox.getValue()));

        HBox partRow = new HBox(6, newPartIdField, newPartNameField, newPartEmailField, newPartRoleBox, addPartBtn);
        partRow.setAlignment(Pos.CENTER_LEFT);

        VBox formsBox = new VBox(6,
                new Label("Create Event"), eventRow,
                new Label("Register Participant"), partRow);
        formsBox.setPadding(new Insets(8));
        formsBox.setStyle("-fx-border-color: #d1d5db; -fx-background-color: #f9fafb;");
        return formsBox;
    }

    private VBox buildRightDetailsPane() {
        selectedEventHeader.setStyle("-fx-font-weight: bold;");

        participantSelector.setPromptText("Select Participant");
        participantSelector.setPrefWidth(210);

        Button registerBtn = new Button("Register for Selected Event");
        registerBtn.setOnAction(e -> {
            CampusEvent selected = eventsTable.getSelectionModel().getSelectedItem();
            controller.onRegisterForEvent(
                    selected == null ? null : selected.getId(),
                    extractParticipantId(participantSelector.getValue()));
        });

        Button cancelBtn = new Button("Cancel Registration");
        cancelBtn.setOnAction(e -> {
            CampusEvent selected = eventsTable.getSelectionModel().getSelectedItem();
            controller.onCancelRegistration(
                    selected == null ? null : selected.getId(),
                    extractParticipantId(participantSelector.getValue()));
        });

        policySelector.setItems(FXCollections.observableArrayList(
                "Open Registration", "Student-Only", "Staff Priority"));
        policySelector.getSelectionModel().selectFirst();

        Button changePolicyBtn = new Button("Apply Policy");
        changePolicyBtn.setOnAction(e -> {
            CampusEvent selected = eventsTable.getSelectionModel().getSelectedItem();
            controller.onChangePolicy(
                    selected == null ? null : selected.getId(),
                    policySelector.getValue());
        });

        Button closeEventBtn = new Button("Close Event");
        closeEventBtn.setOnAction(e -> {
            CampusEvent selected = eventsTable.getSelectionModel().getSelectedItem();
            controller.onCloseEvent(selected == null ? null : selected.getId());
        });

        GridPane actionGrid = new GridPane();
        actionGrid.setHgap(8);
        actionGrid.setVgap(6);
        actionGrid.addRow(0, participantSelector, registerBtn, cancelBtn);
        actionGrid.addRow(1, policySelector, changePolicyBtn, closeEventBtn);

        confirmedList.setPrefHeight(105);
        waitlistView.setPrefHeight(95);

        TabPane observerTabs = new TabPane();
        Tab noticesTab = new Tab("Participant Notices (Observer)", noticesList);
        noticesTab.setClosable(false);
        Tab auditTab = new Tab("Audit Log (Observer)", auditList);
        auditTab.setClosable(false);
        Tab cmdTab = new Tab("Command History", commandLogList);
        cmdTab.setClosable(false);
        observerTabs.getTabs().addAll(noticesTab, auditTab, cmdTab);
        VBox.setVgrow(observerTabs, Priority.ALWAYS);

        VBox box = new VBox(8,
                selectedEventHeader,
                actionGrid,
                new Label("Confirmed Registrations"), confirmedList,
                new Label("Waiting List"), waitlistView,
                observerTabs);
        box.setPadding(new Insets(4, 8, 4, 8));
        return box;
    }

    public void refreshAll(Collection<CampusEvent> events, Collection<Participant> participants,
                           List<String> notices, List<String> audits, List<String> commands) {
        String selectedId = eventsTable.getSelectionModel().getSelectedItem() != null
                ? eventsTable.getSelectionModel().getSelectedItem().getId()
                : null;

        eventsData.setAll(events);
        if (selectedId != null) {
            for (CampusEvent e : eventsData) {
                if (e.getId().equals(selectedId)) {
                    eventsTable.getSelectionModel().select(e);
                    break;
                }
            }
        } else if (!eventsData.isEmpty()) {
            eventsTable.getSelectionModel().selectFirst();
        }
        updateSelectedEventDetails(eventsTable.getSelectionModel().getSelectedItem());

        String currentPart = participantSelector.getValue();
        ObservableList<String> partItems = FXCollections.observableArrayList();
        for (Participant p : participants) {
            partItems.add(p.getId() + " - " + p.getName() + " (" + p.getRole() + ")");
        }
        participantSelector.setItems(partItems);
        if (currentPart != null && partItems.contains(currentPart)) {
            participantSelector.setValue(currentPart);
        } else if (!partItems.isEmpty()) {
            participantSelector.getSelectionModel().selectFirst();
        }

        noticesList.setItems(FXCollections.observableArrayList(notices));
        auditList.setItems(FXCollections.observableArrayList(audits));
        commandLogList.setItems(FXCollections.observableArrayList(commands));

        if (!notices.isEmpty()) {
            noticesList.scrollTo(notices.size() - 1);
        }
        if (!audits.isEmpty()) {
            auditList.scrollTo(audits.size() - 1);
        }
        if (!commands.isEmpty()) {
            commandLogList.scrollTo(commands.size() - 1);
        }
    }

    public void showResult(OperationResult result) {
        String prefix = result.isSuccess() ? "[OK] " : "[REJECTED] ";
        statusLabel.setText(prefix + result.getMessage());
        if (result.isSuccess()) {
            statusLabel.setStyle("-fx-background-color: #ecfdf5; -fx-border-color: #10b981; -fx-text-fill: #065f46; -fx-font-weight: bold;");
        } else {
            statusLabel.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #ef4444; -fx-text-fill: #991b1b; -fx-font-weight: bold;");
        }
    }

    public void showError(String message) {
        statusLabel.setText("[REJECTED] " + message);
        statusLabel.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #ef4444; -fx-text-fill: #991b1b; -fx-font-weight: bold;");
    }

    private void updateSelectedEventDetails(CampusEvent event) {
        if (event == null) {
            selectedEventHeader.setText("No event selected.");
            confirmedList.getItems().clear();
            waitlistView.getItems().clear();
            return;
        }
        selectedEventHeader.setText(String.format("%s — %s (%s) | Seats: %d/%d | %s",
                event.getId(), event.getTitle(), event.getDate(),
                event.getAvailableSeats(), event.getCapacity(), event.getRegistrationStatus()));

        ObservableList<String> confirmed = FXCollections.observableArrayList();
        for (Registration r : event.getConfirmedRegistrations()) {
            confirmed.add(r.toString());
        }
        confirmedList.setItems(confirmed);

        ObservableList<String> waitlisted = FXCollections.observableArrayList();
        for (Registration r : event.getWaitlist()) {
            waitlisted.add(r.toString());
        }
        waitlistView.setItems(waitlisted);
    }

    private String extractParticipantId(String label) {
        if (label == null || !label.contains(" - ")) {
            return label;
        }
        return label.substring(0, label.indexOf(" - ")).trim();
    }
}
