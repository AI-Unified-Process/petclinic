package ai.unifiedprocess.petclinic.shell;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.RouterLink;

/** UC-010: heading, message and the way back. Nothing else may be shown (BR-003). */
abstract class AbstractErrorView extends VerticalLayout implements HasDynamicTitle {

    private final Paragraph message = new Paragraph();

    AbstractErrorView() {
        add(new H1("Something happened..."), message, new RouterLink("Back to Home", WelcomeView.class));
    }

    void showMessage(String text) {
        message.setText(text);
    }

    @Override
    public String getPageTitle() {
        return "Something happened... | AIUP PetClinic";
    }
}
