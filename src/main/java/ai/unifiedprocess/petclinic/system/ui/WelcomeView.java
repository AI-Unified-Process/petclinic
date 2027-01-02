package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-001 View Welcome Page. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("AIUP PetClinic")
public class WelcomeView extends VerticalLayout {

    public WelcomeView() {
        var logo = new Image("images/logo.svg", "AIUP PetClinic logo");
        logo.addClassName("welcome-logo");
        // decorative: the empty alternative text keeps it away from screen readers
        var pets = new Image("images/pets.svg", "");
        pets.addClassName("welcome-pets");
        add(logo, new H2("Welcome"), pets);
    }
}
