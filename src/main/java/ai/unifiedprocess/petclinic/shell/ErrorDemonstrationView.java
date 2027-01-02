package ai.unifiedprocess.petclinic.shell;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-010 BR-004: a route that always fails. */
@Route("oups")
@PageTitle("Error | AIUP PetClinic")
public class ErrorDemonstrationView extends Div implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        throw new UserMessageException(
                "Expected: controller used to showcase what happens when an exception is thrown");
    }
}
