# CSE336s Software Design Patterns — Fall 2026
## Scenario B: Campus Event Management (JavaFX Edition)

- **Team ID:** [Team ID]
- **Assigned Scenario:** Scenario B — Campus Event Management
- **Team Members:**
  1. David Amir Mahrous (ID: 2300228)
  2. Micheal Ehab Tawfik (ID: 2300916)
  3. Youssef Kamel Ibrahim (ID: 2300651)
  4. Kirollos Elkess Antonious (ID: 2300411)
- **Java Version:** Java 17 + JavaFX 17 (`org.openjfx:javafx-controls:17.0.12`)
- **IDE:** Apache NetBeans (Maven project)

---

## 1. Architecture Note (MVC Swap)

This JavaFX edition reuses the exact same `model`, `command`, and `facade` packages as the console version (`EventService`, `CampusEvent`, `EventState`, `RegistrationPolicy`, `EventObserver`, `CommandInvoker`, and `CampusEventFacade`), replacing only the View and Controller:
- **View:** `campusevents.view.JavaFXView`
- **Controller:** `campusevents.controller.JavaFXController`
- **Entry Point:** `campusevents.MainFX`

---

## 2. How to Run

### Option A: Apache NetBeans (Maven — Recommended)
1. Extract `CSE336s_ScenarioB_CampusEvents_JavaFX.zip`.
2. In NetBeans, select **File → Open Project...** and open `CampusEventManagementFX` (recognized automatically as a Maven project via `pom.xml`).
3. Right-click the project → **Run** (or execute `javafx:run`). Maven downloads JavaFX 17 automatically.

### Option B: Command Line (Maven)
```bash
cd CampusEventManagementFX
mvn clean javafx:run
```

### Option C: Command Line (`javac` / `java` with local JavaFX SDK)
```bash
mkdir -p out
javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -d out $(find src -name "*.java")
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -cp out campusevents.MainFX
```

---

## 3. Running the Reproducible Scenario B Demo
Click **Run Reproducible Demo (All 6 Patterns)** in the top toolbar to execute all 7 Scenario B steps (capacity limits, `StudentOnlyPolicy`, `StaffPriorityPolicy`, duplicate/full/closed rejections, automatic waitlist promotion, `Command` undo, and live `ParticipantNotifier` + `AuditLogObserver` tabs).
