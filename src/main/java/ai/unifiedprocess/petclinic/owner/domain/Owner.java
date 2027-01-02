package ai.unifiedprocess.petclinic.owner.domain;

import ai.unifiedprocess.petclinic.system.domain.ResourceNotFoundException;
import java.util.List;

/** An owner with their pets by name and each pet's visits by date. */
public record Owner(int id, ContactDetails contact, List<Pet> pets) {

    /** A pet is only reachable through the owner who owns it (UC-009 BR-003). */
    public Pet pet(int petId) {
        return pets.stream()
                .filter(pet -> pet.id() == petId)
                .findFirst()
                .orElseThrow(ResourceNotFoundException::pet);
    }
}
