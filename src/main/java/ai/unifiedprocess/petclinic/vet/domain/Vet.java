package ai.unifiedprocess.petclinic.vet.domain;

import java.io.Serializable;
import java.util.List;

/**
 * A veterinarian with the names of the specialties held, as listed in the
 * veterinarians grid (UC-002).
 */
public record Vet(Integer id, String firstName, String lastName, List<String> specialties)
        implements Serializable {
}
