package ai.unifiedprocess.petclinic.shell;

import ai.unifiedprocess.petclinic.owner.ui.FindOwnersView;
import ai.unifiedprocess.petclinic.vet.ui.VeterinariansView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;

/** The application shell: header and navigation drawer around every view, the error view included. */
@Layout
public class MainLayout extends AppLayout {

    public MainLayout() {
        Span title = new Span("AIUP PetClinic");
        title.getStyle().setFontWeight(600);

        SideNav navigation = new SideNav();
        navigation.addItem(
                new SideNavItem("Home", WelcomeView.class, VaadinIcon.HOME.create()),
                new SideNavItem("Find Owners", FindOwnersView.class, VaadinIcon.SEARCH.create()),
                new SideNavItem("Veterinarians", VeterinariansView.class, VaadinIcon.DOCTOR.create()),
                new SideNavItem("Error", ErrorDemonstrationView.class, VaadinIcon.WARNING.create()));

        addToNavbar(new DrawerToggle(), title);
        addToDrawer(new Scroller(navigation));
    }
}
