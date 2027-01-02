package ai.unifiedprocess.petclinic.owner.domain;

import java.util.List;

public record Pet(int id, PetDetails details, List<Visit> visits) {
}
