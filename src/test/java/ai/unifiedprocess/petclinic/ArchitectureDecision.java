package ai.unifiedprocess.petclinic;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Names the accepted decisions in {@code docs/architecture/decisions/} that an
 * architecture test enforces.
 *
 * <p>The test names the ADR, never the other way round. A rule that no ADR
 * decides carries no annotation.
 */
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ArchitectureDecision {

	String[] value();

}
