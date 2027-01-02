package ai.unifiedprocess.petclinic.owner.domain;

/** A customer of the clinic. The id is null until the owner is stored. */
public record Owner(Long id, String firstName, String lastName, String address, String city, String telephone) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
