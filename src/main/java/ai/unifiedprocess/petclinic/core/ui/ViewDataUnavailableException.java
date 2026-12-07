package ai.unifiedprocess.petclinic.core.ui;

/**
 * A data read that failed after navigation had finished, such as the first
 * lazy grid fetch (UC-002 A2) or a fetch while the user scrolls (UC-002 A3).
 * A dedicated type, because
 * {@code ErrorHandlerUtil} redirects only to the error view whose handled
 * type equals the exception's class.
 */
public class ViewDataUnavailableException extends RuntimeException {

    public ViewDataUnavailableException(Throwable cause) {
        super("The data of the view could not be retrieved", cause);
    }
}
