package ai.unifiedprocess.petclinic.core.ui;

/**
 * A view's data could not be read after navigation had finished — a lazy grid
 * fetch, where the router no longer turns an exception into an error view
 * (process.md, "Failure paths"). Handled by {@link ViewDataUnavailableErrorView}.
 */
public class ViewDataUnavailableException extends RuntimeException {

    public ViewDataUnavailableException(Throwable cause) {
        super("View data could not be retrieved", cause);
    }
}
