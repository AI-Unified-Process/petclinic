package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.ParentLayout;
import com.vaadin.flow.router.RouterLink;

/** UC-010 View Application Error: heading, message and the way back, and nothing else (BR-003). */
@ParentLayout(MainLayout.class)
@PageTitle("Error")
abstract class ErrorPage<E extends Exception> extends VerticalLayout implements HasErrorParameter<E> {

    private final Paragraph message = new Paragraph();

    protected ErrorPage() {
        add(new H2("Something happened..."), message, new RouterLink("Back to Home", WelcomeView.class));
    }

    protected void show(String text) {
        message.setText(text);
    }
}
