package campusevents.command;

import campusevents.model.OperationResult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Command Invoker: Executes commands, tracks undoable history, and records command execution logs.
 */
public class CommandInvoker {
    private final Deque<EventCommand> undoStack = new ArrayDeque<>();
    private final List<String> commandLog = new ArrayList<>();

    public OperationResult executeCommand(EventCommand command) {
        OperationResult result = command.execute();
        if (result.isSuccess()) {
            undoStack.push(command);
            commandLog.add("EXECUTED: " + command.getDescription());
        } else {
            commandLog.add("REJECTED: " + command.getDescription() + " -> " + result.getMessage());
        }
        return result;
    }

    public OperationResult undoLastCommand() {
        if (undoStack.isEmpty()) {
            return OperationResult.fail("Nothing to undo.");
        }
        EventCommand last = undoStack.pop();
        OperationResult result = last.undo();
        commandLog.add("UNDO (" + (result.isSuccess() ? "OK" : "FAILED") + "): " + last.getDescription());
        return result;
    }

    public List<String> getCommandLog() {
        return Collections.unmodifiableList(commandLog);
    }
}
