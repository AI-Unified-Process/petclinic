package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import ai.unifiedprocess.petclinic.shared.ui.SaveButton;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** The search form. {@link OwnersView} searches and comes back to this screen with the term when no owner matches. */
@Route(value = "owners/find", layout = MainLayout.class)
@PageTitle("Find Owners")
public class FindOwnersView extends VerticalLayout implements BeforeEnterObserver {

    private final TextField lastName = new TextField("Last Name");

    public FindOwnersView() {
        lastName.setAutofocus(true);
        lastName.setManualValidation(true);
        var find = new SaveButton("Find Owner", this::search, lastName);
        var add = new Button("Add Owner", click -> click.getSource().getUI()
                .ifPresent(ui -> ui.navigate(RegisterOwnerView.class)));
        add(new H1("Find Owners"), lastName, new HorizontalLayout(find, add));
    }

    private void search() {
        getUI().ifPresent(ui -> ui.navigate(OwnersView.class, OwnersView.search(lastName.getValue())));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var unsuccessfulTerm = event.getLocation().getQueryParameters().getSingleParameter(OwnersView.LAST_NAME);
        lastName.setValue(unsuccessfulTerm.orElse(""));
        lastName.setErrorMessage("has not been found");
        lastName.setInvalid(unsuccessfulTerm.isPresent());
    }
}
