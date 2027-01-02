package ai.unifiedprocess.petclinic.system.ui;

import ai.unifiedprocess.petclinic.system.domain.DemonstrationException;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

/** UC-010 BR-004: opening it always fails. */
@Route(value = "oups", layout = MainLayout.class)
public class ErrorDemonstrationView extends Div implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        throw new DemonstrationException();
    }
}
