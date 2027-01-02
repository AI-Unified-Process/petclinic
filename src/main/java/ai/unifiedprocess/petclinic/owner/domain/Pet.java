package ai.unifiedprocess.petclinic.owner.domain;

import java.time.LocalDate;

/** An animal of an owner. The id is null until the pet is stored. */
public record Pet(Long id, String name, LocalDate birthDate, PetType type) {
}
