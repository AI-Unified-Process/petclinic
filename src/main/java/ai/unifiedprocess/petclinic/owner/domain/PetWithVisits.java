package ai.unifiedprocess.petclinic.owner.domain;

import java.util.List;

public record PetWithVisits(Pet pet, List<Visit> visits) {
}
