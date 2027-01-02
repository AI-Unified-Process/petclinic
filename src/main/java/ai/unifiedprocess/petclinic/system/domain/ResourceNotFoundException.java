package ai.unifiedprocess.petclinic.system.domain;

/** The requested record does not exist (UC-010 A1). */
public class ResourceNotFoundException extends UserFacingException {

    private ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException owner() {
        return new ResourceNotFoundException("Owner not found");
    }

    public static ResourceNotFoundException pet() {
        return new ResourceNotFoundException("Pet not found");
    }
}
