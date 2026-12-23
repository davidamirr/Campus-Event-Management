# CSE336s Software Design Patterns — Fall 2026

## Scenario B: Campus Event Management

* **Team ID:** \[Team ID\]

* **Assigned Scenario:** Scenario B — Campus Event Management

* **Team Members:**

  1. David Amir Mahrous (ID: 2300228)

  2. Micheal Ehab Tawfik (ID: 2300916)

  3. Youssef Kamel Ibrahim (ID: 2300651)

  4. Kirollos Elkess Antonious (ID: 2300411)

* **Java Version:** Java 17 (JDK 17, compatible with JDK 11+)

* **IDE:** Apache NetBeans (Ant Java Application project)

## 1. Project Structure

```
CampusEventManagement/
├── build.xml
├── manifest.mf
├── nbproject/
│   ├── project.xml
│   └── project.properties
└── src/
    └── campusevents/
        ├── Main.java
        ├── command/
        │   ├── CancelRegistrationCommand.java
        │   ├── CommandInvoker.java
        │   ├── CreateEventCommand.java
        │   ├── EventCommand.java
        │   └── RegisterParticipantCommand.java
        ├── controller/
        │   └── EventController.java
        ├── facade/
        │   └── CampusEventFacade.java
        ├── model/
        │   ├── CampusEvent.java
        │   ├── EventService.java
        │   ├── OperationResult.java
        │   ├── Participant.java
        │   ├── ParticipantRole.java
        │   ├── Registration.java
        │   ├── RegistrationStatus.java
        │   ├── observer/
        │   │   ├── AuditLogObserver.java
        │   │   ├── EventNotification.java
        │   │   ├── EventObserver.java
        │   │   ├── EventSubject.java
        │   │   └── ParticipantNotifier.java
        │   ├── policy/
        │   │   ├── OpenRegistrationPolicy.java
        │   │   ├── RegistrationPolicy.java
        │   │   ├── StaffPriorityPolicy.java
        │   │   └── StudentOnlyPolicy.java
        │   └── state/
        │       ├── ClosedState.java
        │       ├── EventState.java
        │       ├── FullWaitlistState.java
        │       └── OpenState.java
        └── view/
            └── ConsoleView.java


```

## 2. How to Run

### Option A: Apache NetBeans

1. Extract `CSE336s_ScenarioB_CampusEvents.zip`.

2. In NetBeans, select **File → Open Project...** and choose the `CampusEventManagement` folder.

3. Click **Run Project (F6)**. The application runs the reproducible Scenario B demo automatically and then enters the interactive console menu.

### Option B: Command Line (`javac` / `java`)

From inside the `CampusEventManagement` directory:

```
mkdir -p out
javac -d out $(find src -name "*.java")

# Run reproducible demo only:
java -cp out campusevents.Main --demo

# Run demo followed by interactive console menu:
java -cp out campusevents.Main


```

## 3. Exact Demonstration Sequence (Features & 6 Design Patterns)

When `Main` runs (or when option `1` is selected in the interactive menu), `EventController.runReproducibleDemo()` executes the following sequence:

1. **Create Limited-Capacity Events (`Facade` + `Command` + `State = OPEN`)**:

   * Creates `DEMO-101` (*AI & Design Patterns Workshop*, capacity `2`, waitlist enabled, `StudentOnlyPolicy`) and `DEMO-102` (*Faculty Briefing*, capacity `1`, waitlist disabled, `StaffPriorityPolicy`).

2. **Apply Policy 1 & Trigger Full Capacity (`Strategy: StudentOnlyPolicy` + `State: OpenState → FullWaitlistState`)**:

   * Rejects `P04` (`STAFF`) under `StudentOnlyPolicy`.

   * Registers `P01` (`STUDENT`) and `P02` (`STUDENT`), filling `DEMO-101` (`2/2`) and transitioning its state to `FullWaitlistState`.

3. **Reject Invalid Operations**:

   * Rejects duplicate registration for `P01` on `DEMO-101`.

   * Fills `DEMO-102` with `P04` (`1/1`), then rejects `P01` because `DEMO-102` is full and has `waitlistAllowed = false`.

4. **Switch Policy at Runtime & Queue Waitlist (`Strategy: StaffPriorityPolicy`)**:

   * Switches `DEMO-101` to `StaffPriorityPolicy`.

   * Rejects `P05` (`GUEST`).

   * Adds `P03` (`STUDENT`, priority 2) and `P04` (`STAFF`, priority 1) to the waitlist; `P04` is ordered ahead of `P03`.

5. **Cancel Confirmed Seat & Promote Waitlist (`State: FullWaitlistState` + `Observer`)**:

   * Cancels `P01` on `DEMO-101`; `FullWaitlistState` promotes `P04` (`STAFF`) to `CONFIRMED`.

   * Rejects an invalid cancellation for non-existent participant `P99`.

6. **Command Undo & Event Closure (`Command: undoLastAction()` + `State: ClosedState`)**:

   * Registers `P01` onto the waitlist via `RegisterParticipantCommand`, then calls `undoLastAction()` to reverse it.

   * Closes `DEMO-101` (`ClosedState`) and verifies further registrations are rejected.

7. **Observer Outputs (`ParticipantNotifier` & `AuditLogObserver`)**:

   * Prints all participant-facing notices, the chronological audit log, and the command execution history.