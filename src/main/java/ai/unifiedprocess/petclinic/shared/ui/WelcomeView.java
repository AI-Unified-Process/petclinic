package ai.unifiedprocess.petclinic.shared.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "", layout = MainLayout.class)
@PageTitle("PetClinic")
public class WelcomeView extends VerticalLayout {

    public WelcomeView() {
        var picture = new Image("images/pets.svg", "A dog and a cat sitting side by side");
        picture.addClassName("welcome-picture");
        add(new H1("Welcome"),
                new Paragraph("PetClinic looks after the animals of our town and keeps their history in one place."),
                picture);
    }
}
