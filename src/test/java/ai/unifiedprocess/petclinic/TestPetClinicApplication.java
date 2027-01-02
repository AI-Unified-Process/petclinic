package ai.unifiedprocess.petclinic;

import org.springframework.boot.SpringApplication;

/** Starts the application locally with a database from Testcontainers: {@code ./mvnw spring-boot:test-run}. */
public class TestPetClinicApplication {

    public static void main(String[] args) {
        SpringApplication.from(PetClinicApplication::main).with(TestcontainersConfiguration.class).run(args);
    }
}
