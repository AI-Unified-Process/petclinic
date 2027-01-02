package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.system.domain.ResourceNotFoundException;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import java.util.function.Supplier;

/** The identifiers in the addresses of an owner's views. */
final class OwnerRoutes {

    static final String OWNER = "owners/:ownerId([0-9]+)";
    static final String PET = OWNER + "/pets/:petId([0-9]+)";

    private OwnerRoutes() {
    }

    static int ownerId(BeforeEnterEvent event) {
        return id(event, "ownerId", ResourceNotFoundException::owner);
    }

    static int petId(BeforeEnterEvent event) {
        return id(event, "petId", ResourceNotFoundException::pet);
    }

    static RouteParameters of(int ownerId) {
        return new RouteParameters(new RouteParam("ownerId", ownerId));
    }

    static RouteParameters of(int ownerId, int petId) {
        return new RouteParameters(new RouteParam("ownerId", ownerId), new RouteParam("petId", petId));
    }

    static void open(Class<? extends Component> view, RouteParameters parameters) {
        UI.getCurrent().navigate(view, parameters);
    }

    static void openDetails(int ownerId) {
        open(OwnerDetailsView.class, of(ownerId));
    }

    private static int id(BeforeEnterEvent event, String name, Supplier<ResourceNotFoundException> notFound) {
        try {
            return Integer.parseInt(event.getRouteParameters().get(name).orElseThrow());
        } catch (NumberFormatException _) {
            // digits only, but larger than any identifier
            throw notFound.get();
        }
    }
}
