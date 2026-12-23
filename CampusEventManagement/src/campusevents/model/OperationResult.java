package campusevents.model;

/**
 * Value object encapsulating the outcome of a registration, cancellation, or event command.
 */
public class OperationResult {
    private final boolean success;
    private final String message;
    private final RegistrationStatus resultingStatus;
    private final Participant promotedParticipant;

    public OperationResult(boolean success, String message, RegistrationStatus resultingStatus,
                           Participant promotedParticipant) {
        this.success = success;
        this.message = message;
        this.resultingStatus = resultingStatus;
        this.promotedParticipant = promotedParticipant;
    }

    public static OperationResult ok(String message) {
        return new OperationResult(true, message, null, null);
    }

    public static OperationResult ok(String message, RegistrationStatus status) {
        return new OperationResult(true, message, status, null);
    }

    public static OperationResult okWithPromotion(String message, RegistrationStatus status, Participant promoted) {
        return new OperationResult(true, message, status, promoted);
    }

    public static OperationResult fail(String message) {
        return new OperationResult(false, message, null, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public RegistrationStatus getResultingStatus() {
        return resultingStatus;
    }

    public Participant getPromotedParticipant() {
        return promotedParticipant;
    }
}
