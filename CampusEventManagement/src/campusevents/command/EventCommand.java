package campusevents.command;

import campusevents.model.OperationResult;

/**
 * Command Pattern: Encapsulates an event management action with execute and undo support.
 */
public interface EventCommand {
    OperationResult execute();

    OperationResult undo();

    String getDescription();
}
