package ai.unifiedprocess.petclinic.shared.ui;

import ai.unifiedprocess.petclinic.owner.ui.FindOwnersView;
import ai.unifiedprocess.petclinic.vet.ui.VetsView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

/** The application frame: a header and a drawer with the navigation menu around every screen. */
public class MainLayout extends AppLayout {

    public MainLayout() {
        var clinicName = new Span(VaadinIcon.HEART.create(), new Span("PetClinic"));
        clinicName.addClassName("clinic-name");
        addToNavbar(new DrawerToggle(), clinicName);
        addToDrawer(new Scroller(navigationMenu()));
    }

    private static SideNav navigationMenu() {
        var menu = new SideNav();
        menu.getElement().setAttribute("aria-label", "Main navigation");
        menu.addItem(
                new SideNavItem("Home", WelcomeView.class, VaadinIcon.HOME.create()),
                new SideNavItem("Find Owners", FindOwnersView.class, VaadinIcon.SEARCH.create()),
                new SideNavItem("Veterinarians", VetsView.class, VaadinIcon.DOCTOR.create()),
                new SideNavItem("Error", ErrorDemonstrationView.class, VaadinIcon.WARNING.create()));
        return menu;
    }
}
