# CSE336s Software Design Patterns — Fall 2026

## Scenario B: Campus Event Management

* **Assigned Scenario:** Scenario B — Campus Event Management
* **Team Members:**
  1. David Amir Mahrous (ID: 2300228)
  2. Micheal Ehab Tawfik (ID: 2300916)
  3. Youssef Kamel Ibrahim (ID: 2300651)
  4. Kirollos Elkess Antonious (ID: 2300411)
* **Java Version:** Java 17 (JDK 17)
* **IDE:** Apache NetBeans

---

## 1. Repository Structure

```
Campus-Event-Management/
├── CampusEventManagement/        # Console application (Ant / NetBeans project)
│   ├── build.xml
│   ├── manifest.mf
│   ├── nbproject/
│   ├── README.md
│   └── src/campusevents/
├── CampusEventManagementFX/      # JavaFX GUI application (Maven / NetBeans project)
│   ├── pom.xml
│   ├── README.md
│   └── src/
├── Design_Report.pdf             # Software design report deliverable
├── UML_Class_Diagram.pdf         # UML class diagram deliverable
├── .gitignore
└── README.md
```

---

## 2. Subprojects & Deliverables

* **`CampusEventManagement/` (Console App — Ant / NetBeans):** Command-line implementation of the Campus Event Management system featuring a reproducible Scenario B demonstration and an interactive console menu.
* **`CampusEventManagementFX/` (JavaFX App — Maven / NetBeans):** Graphical desktop application built with JavaFX and Maven providing an interactive UI over the same core architecture.
* **`Design_Report.pdf`:** Root-level design report explaining the architecture, scenario requirements, and design pattern choices.
* **`UML_Class_Diagram.pdf`:** Root-level UML class diagram illustrating the system structure and pattern relationships.

---

## 3. How to Run

### Option A: Apache NetBeans (Both Versions)
1. In NetBeans, select **File → Open Project...**.
2. Choose either `CampusEventManagement` (Ant project) or `CampusEventManagementFX` (Maven project).
3. Press **F6** (**Run Project**) to build and launch the selected application.

### Option B: Console Version via Command Line (`javac` / `java`)
From inside the `CampusEventManagement` directory:
```bash
mkdir -p out
javac -d out $(find src -name "*.java")

# Run reproducible demo only:
java -cp out campusevents.Main --demo

# Run demo followed by interactive console menu:
java -cp out campusevents.Main
```

### Option C: JavaFX Version via Maven (`mvn javafx:run`)
From inside the `CampusEventManagementFX` directory:
```bash
mvn javafx:run
```

---

## 4. Design Patterns Implemented (6 Patterns)

1. **MVC (Model–View–Controller):** Separates domain logic and data (`model`), user interaction (`view`), and application coordination (`controller`).
2. **Strategy:** Encapsulates interchangeable registration eligibility policies (`StudentOnlyPolicy`, `StaffPriorityPolicy`, `OpenRegistrationPolicy`) behind `RegistrationPolicy` so policies can be switched at runtime.
3. **Observer:** Decouples event state changes and registration updates from notification and logging via `EventSubject`, `EventObserver`, `ParticipantNotifier`, and `AuditLogObserver`.
4. **State:** Models event lifecycle behavior (`OpenState`, `FullWaitlistState`, `ClosedState`) behind `EventState` to enforce valid transitions, waitlist promotion, and closure rules.
5. **Command:** Encapsulates operations (`CreateEventCommand`, `RegisterParticipantCommand`, `CancelRegistrationCommand`) with execution history and undo support via `CommandInvoker`.
6. **Facade:** Provides a simplified, unified API (`CampusEventFacade`) coordinating the underlying model, commands, policies, states, and observers.
