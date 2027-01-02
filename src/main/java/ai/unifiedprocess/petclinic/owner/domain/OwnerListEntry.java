package ai.unifiedprocess.petclinic.owner.domain;

import java.util.List;

/** An owner as the owners list shows it. */
public record OwnerListEntry(Owner owner, List<String> petNames) {
}
