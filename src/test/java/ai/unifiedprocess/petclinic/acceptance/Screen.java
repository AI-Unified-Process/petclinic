package ai.unifiedprocess.petclinic.acceptance;

import ai.unifiedprocess.petclinic.owner.ui.AddPetView;
import ai.unifiedprocess.petclinic.owner.ui.BookVisitView;
import ai.unifiedprocess.petclinic.owner.ui.EditOwnerView;
import ai.unifiedprocess.petclinic.owner.ui.EditPetView;
import ai.unifiedprocess.petclinic.owner.ui.FindOwnersView;
import ai.unifiedprocess.petclinic.owner.ui.OwnerView;
import ai.unifiedprocess.petclinic.owner.ui.OwnersView;
import ai.unifiedprocess.petclinic.owner.ui.RegisterOwnerView;
import ai.unifiedprocess.petclinic.shared.ui.ErrorView;
import ai.unifiedprocess.petclinic.shared.ui.WelcomeView;
import ai.unifiedprocess.petclinic.vet.ui.VetsView;
import com.vaadin.flow.component.Component;

import java.util.Arrays;

/** The screens under the names that the specification gives them. */
enum Screen {

    WELCOME("Welcome", "/", WelcomeView.class, "Welcome"),
    VETERINARIANS("Veterinarians", "/vets", VetsView.class, "Veterinarians"),
    FIND_OWNERS("Find Owners", "/owners/find", FindOwnersView.class, "Find Owners"),
    OWNERS("Owners", "/owners", OwnersView.class, "Owners"),
    REGISTER_OWNER("Register Owner", "/owners/new", RegisterOwnerView.class, "Owner"),
    OWNER_RECORD("Owner Record", "/owners/{owner}", OwnerView.class, "Owner Information"),
    EDIT_OWNER("Edit Owner", "/owners/{owner}/edit", EditOwnerView.class, "Owner"),
    ADD_PET("Add Pet", "/owners/{owner}/pets/new", AddPetView.class, "New Pet"),
    EDIT_PET("Edit Pet", "/owners/{owner}/pets/{pet}/edit", EditPetView.class, "Pet"),
    BOOK_VISIT("Book Visit", "/owners/{owner}/pets/{pet}/visits/new", BookVisitView.class, "New Visit"),
    ERROR("Error", "/oups", ErrorView.class, "Something happened...");

    private final String title;
    private final String address;
    private final Class<? extends Component> view;
    private final String heading;

    Screen(String title, String address, Class<? extends Component> view, String heading) {
        this.title = title;
        this.address = address;
        this.view = view;
        this.heading = heading;
    }

    static Screen named(String title) {
        return Arrays.stream(values()).filter(screen -> screen.title.equals(title)).findFirst().orElseThrow();
    }

    String address() {
        return address;
    }

    String address(long ownerId) {
        return address.replace("{owner}", String.valueOf(ownerId));
    }

    String address(long ownerId, long petId) {
        return address(ownerId).replace("{pet}", String.valueOf(petId));
    }

    Class<? extends Component> view() {
        return view;
    }

    String heading() {
        return heading;
    }
}
