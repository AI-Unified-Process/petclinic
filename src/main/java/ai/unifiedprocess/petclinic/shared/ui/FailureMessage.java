package ai.unifiedprocess.petclinic.shared.ui;

import ai.unifiedprocess.petclinic.shared.domain.UserMessageException;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import org.springframework.core.NestedExceptionUtils;

/** Tells in plain language what went wrong and offers the way back to the home page. */
class FailureMessage extends VerticalLayout {

    FailureMessage(Throwable failure) {
        this("Something happened...", messageOf(failure));
    }

    FailureMessage(String heading, String message) {
        add(new H1(heading), new Paragraph(message), new RouterLink("Home", WelcomeView.class));
    }

    private static String messageOf(Throwable failure) {
        return NestedExceptionUtils.getMostSpecificCause(failure) instanceof UserMessageException forTheUser
                ? forTheUser.getMessage()
                : "An unexpected error occurred. Please try again.";
    }
}
