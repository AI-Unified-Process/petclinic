package ai.unifiedprocess.petclinic.vet.domain;

import java.util.List;

/** A veterinarian with the names of their specialties in alphabetical order. */
public record Vet(int id, String firstName, String lastName, List<String> specialties) {
}
