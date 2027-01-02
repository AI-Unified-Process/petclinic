package ai.unifiedprocess.petclinic.vet.domain;

import java.util.List;

public record Vet(int id, String firstName, String lastName, List<String> specialties) {
}
