package ai.unifiedprocess.petclinic.features;

import io.cucumber.java.ParameterType;

/** The words of the scenarios that are not plain text. */
public class ParameterTypes {

    @ParameterType("Visitor|Clinic User")
    public String actor(String actor) {
        return actor;
    }

    /** The end of the address of a pet's form. */
    @ParameterType("edit|visit")
    public String petForm(String form) {
        return form.equals("edit") ? "/edit" : "/visits/new";
    }
}
