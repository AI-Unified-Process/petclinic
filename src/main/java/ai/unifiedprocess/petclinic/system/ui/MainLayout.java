package ai.unifiedprocess.petclinic.system.ui;

import ai.unifiedprocess.petclinic.owner.ui.FindOwnersView;
import ai.unifiedprocess.petclinic.vet.ui.VeterinariansView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

/** The application shell around every view, the error view included (FR-002, NFR-005). */
public class MainLayout extends AppLayout {

    public MainLayout() {
        var toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu");
        var title = new Span("AIUP PetClinic");
        title.addClassName("app-title");
        addToNavbar(toggle, title);

        var navigation = new SideNav();
        navigation.addItem(
                new SideNavItem("Home", WelcomeView.class, VaadinIcon.HOME.create()),
                new SideNavItem("Find Owners", FindOwnersView.class, VaadinIcon.SEARCH.create()),
                new SideNavItem("Veterinarians", VeterinariansView.class, VaadinIcon.DOCTOR.create()),
                new SideNavItem("Error", ErrorDemonstrationView.class, VaadinIcon.WARNING.create()));
        addToDrawer(new Scroller(navigation));
    }
}
