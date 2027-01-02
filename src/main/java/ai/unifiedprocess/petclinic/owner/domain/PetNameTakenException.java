package ai.unifiedprocess.petclinic.owner.domain;

/** Another pet of the owner got the name between the check of the form and the write (UC-007 A7, UC-008 A8). */
public class PetNameTakenException extends RuntimeException {

    PetNameTakenException(Throwable cause) {
        super(cause);
    }
}
