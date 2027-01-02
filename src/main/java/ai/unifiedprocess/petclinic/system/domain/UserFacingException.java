package ai.unifiedprocess.petclinic.system.domain;

/**
 * A failure whose message was written for the user. Only these messages reach the error view (UC-010 BR-003).
 */
public abstract class UserFacingException extends RuntimeException {

    protected UserFacingException(String message) {
        super(message);
    }
}
