package ai.unifiedprocess.petclinic.owner.domain;

/** The owner got another pet with this name between the form's check and the write (UC-007 A7, UC-008 A8). */
public class PetNameTakenException extends RuntimeException {

    PetNameTakenException(Throwable cause) {
        super("The owner already has a pet with this name", cause);
    }
}
