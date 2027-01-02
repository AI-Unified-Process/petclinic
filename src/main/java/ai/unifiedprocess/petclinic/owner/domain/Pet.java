package ai.unifiedprocess.petclinic.owner.domain;

import java.util.List;

/** A pet with its visits in chronological order. */
public record Pet(int id, PetDetails details, List<Visit> visits) {
}
