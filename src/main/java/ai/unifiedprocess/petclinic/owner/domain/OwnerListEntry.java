package ai.unifiedprocess.petclinic.owner.domain;

import java.util.List;

/** One row of the owners list. */
public record OwnerListEntry(int id, ContactDetails contact, List<String> petNames) {
}
