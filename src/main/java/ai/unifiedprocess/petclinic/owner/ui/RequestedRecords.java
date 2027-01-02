package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.owner.domain.Pet;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import ai.unifiedprocess.petclinic.shell.ResourceNotFoundException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Finds the owner and the pet an address names, or fails with the message of UC-010 BR-003. */
@Component
class RequestedRecords {

    static final String OWNER_ID = "ownerId";
    static final String PET_ID = "petId";

    private final OwnerRepository owners;
    private final PetRepository pets;

    RequestedRecords(OwnerRepository owners, PetRepository pets) {
        this.owners = owners;
        this.pets = pets;
    }

    Owner owner(BeforeEnterEvent event) {
        return id(event, OWNER_ID).flatMap(owners::findById).orElseThrow(ResourceNotFoundException::owner);
    }

    Pet pet(BeforeEnterEvent event, Owner owner) {
        return id(event, PET_ID)
                .flatMap(petId -> pets.findByIdAndOwner(petId, owner.id()))
                .orElseThrow(ResourceNotFoundException::pet);
    }

    private static Optional<Integer> id(BeforeEnterEvent event, String parameter) {
        try {
            return event.getRouteParameters().get(parameter).map(Integer::valueOf);
        } catch (NumberFormatException _) {
            return Optional.empty(); // more digits than an identifier can have
        }
    }

    static RouteParameters parameters(int ownerId) {
        return new RouteParameters(OWNER_ID, String.valueOf(ownerId));
    }

    static RouteParameters parameters(int ownerId, int petId) {
        return new RouteParameters(
                new RouteParam(OWNER_ID, String.valueOf(ownerId)), new RouteParam(PET_ID, String.valueOf(petId)));
    }
}
