package ai.unifiedprocess.petclinic.system.domain;

/** The failure that only exists to show the error view (UC-010 BR-004). */
public class DemonstrationException extends UserFacingException {

    public DemonstrationException() {
        super("Expected: controller used to showcase what happens when an exception is thrown");
    }
}
