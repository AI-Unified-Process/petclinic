package ai.unifiedprocess.petclinic.shell;

/** UC-010 A1: the address names an owner or a pet that does not exist. */
public class ResourceNotFoundException extends UserMessageException {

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
