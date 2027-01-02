package ai.unifiedprocess.petclinic.vet.domain;

import java.util.List;

public record Vet(Long id, String firstName, String lastName, List<String> specialties) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
