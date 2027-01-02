package ai.unifiedprocess.petclinic.shell;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-001 View Welcome Page */
@Route("")
@PageTitle("Welcome | AIUP PetClinic")
public class WelcomeView extends VerticalLayout {

    public WelcomeView() {
        Image logo = new Image("images/logo.svg", "AIUP PetClinic logo");
        logo.setId("clinic-logo");
        logo.setWidth("64px");

        // decorative: the empty alternative text keeps it out of a screen reader's way
        Image picture = new Image("images/pets.svg", "");
        picture.setId("welcome-picture");
        picture.addClassName("welcome-picture");

        add(logo, new H1("Welcome"), picture);
    }
}
