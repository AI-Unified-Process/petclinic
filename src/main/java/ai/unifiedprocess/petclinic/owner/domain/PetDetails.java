package ai.unifiedprocess.petclinic.owner.domain;

import java.time.LocalDate;

/** What a clinic user enters about a pet. */
public record PetDetails(String name, LocalDate birthDate, PetType type) {
}
