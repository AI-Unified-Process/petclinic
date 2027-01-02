package ai.unifiedprocess.petclinic.owner.domain;

import java.util.List;

public record OwnerWithPetNames(Owner owner, List<String> petNames) {
}
