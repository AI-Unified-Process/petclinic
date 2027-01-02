package ai.unifiedprocess.petclinic.shared.domain;

/**
 * A failure whose message is written for the person at the screen. The error page shows the message of this exception
 * only. The message of any other exception may contain technical detail and stays in the server log.
 */
public class UserMessageException extends RuntimeException {

    public UserMessageException(String message) {
        super(message);
    }
}
