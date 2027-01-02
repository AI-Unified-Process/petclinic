package ai.unifiedprocess.petclinic.owner.domain;

import java.time.LocalDate;

public record Visit(LocalDate date, String description) {
}
