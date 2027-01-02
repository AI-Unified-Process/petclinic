package ai.unifiedprocess.petclinic.shell;

/**
 * A failure whose message the application wrote for the user. Only these messages reach the error view
 * (UC-010 BR-003).
 */
public class UserMessageException extends RuntimeException {

    public UserMessageException(String message) {
        super(message);
    }
}
