package ai.unifiedprocess.petclinic.owner.ui;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;

/** The numbers of an owner and a pet in the address of a screen. */
final class RecordParameters {

    private static final String OWNER_ID = "ownerId";
    private static final String PET_ID = "petId";

    /** Up to 18 digits, so that every match fits into a long. Any other text is an address that does not exist. */
    private static final String NUMBER = "([0-9]{1,18})";

    static final String OWNER_ROUTE = "owners/:" + OWNER_ID + NUMBER;
    static final String PET_ROUTE = OWNER_ROUTE + "/pets/:" + PET_ID + NUMBER;

    private RecordParameters() {
    }

    static RouteParameters of(long ownerId) {
        return new RouteParameters(OWNER_ID, String.valueOf(ownerId));
    }

    static RouteParameters of(long ownerId, long petId) {
        return new RouteParameters(
                new RouteParam(OWNER_ID, String.valueOf(ownerId)),
                new RouteParam(PET_ID, String.valueOf(petId)));
    }

    static long ownerId(BeforeEnterEvent event) {
        return event.getRouteParameters().getLong(OWNER_ID).orElseThrow();
    }

    static long petId(BeforeEnterEvent event) {
        return event.getRouteParameters().getLong(PET_ID).orElseThrow();
    }
}
