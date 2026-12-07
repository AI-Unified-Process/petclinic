package ai.unifiedprocess.petclinic.core.ui;

import ai.unifiedprocess.petclinic.welcome.ui.ViewWelcomePageView;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

/**
 * The content of the application error view (UC-010 step 3): a heading, the
 * message for the user, and a "Back to Home" link.
 */
public class ErrorPanel extends Composite<VerticalLayout> {

    /** The generic message of every failure the application did not word (UC-010 BR-003). */
    public static final String GENERIC_MESSAGE =
            "An unexpected error occurred. Please try again later.";

    private final Paragraph message = new Paragraph();

    public ErrorPanel() {
        H2 heading = new H2("Something happened...");
        heading.addClassNames("page-heading");
        RouterLink backToHome = new RouterLink("Back to Home", ViewWelcomePageView.class);

        VerticalLayout content = getContent();
        content.addClassNames("error-panel");
        content.add(heading, message, backToHome);
    }

    /** Shows a message the application wrote for the user — never a failure's own text. */
    public void showMessage(String text) {
        message.setText(text);
    }
}
