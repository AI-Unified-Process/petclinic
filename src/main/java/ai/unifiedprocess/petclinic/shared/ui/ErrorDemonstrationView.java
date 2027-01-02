package ai.unifiedprocess.petclinic.shared.ui;

import ai.unifiedprocess.petclinic.shared.domain.UserMessageException;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

/** Fails on purpose, so that the error handling can be shown at any time. */
@Route(value = "oups", layout = MainLayout.class)
public class ErrorDemonstrationView extends Div implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        throw new UserMessageException(
                "Expected: controller used to showcase what happens when an exception is thrown");
    }
}
