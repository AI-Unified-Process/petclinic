package ai.unifiedprocess.petclinic.vet.domain;

import java.io.Serializable;
import java.util.List;

/**
 * A veterinarian with the names of the specialties they hold, as the vet
 * directory lists it (UC-002).
 *
 * @param id unique identifier
 * @param firstName the vet's first name
 * @param lastName the vet's last name
 * @param specialties specialty names, alphabetically; empty when none are held
 */
public record Vet(Integer id, String firstName, String lastName, List<String> specialties)
        implements Serializable {

    public Vet {
        specialties = List.copyOf(specialties);
    }
}
