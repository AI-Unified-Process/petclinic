package ai.unifiedprocess.petclinic.owner.domain;

/** What a clinic user enters about an owner. */
public record ContactDetails(String firstName, String lastName, String address, String city, String telephone) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
