package ai.unifiedprocess.petclinic;

import org.springframework.boot.SpringApplication;

/** Runs the application with a throwaway database: {@code ./mvnw spring-boot:test-run}. */
public class TestPetclinicApplication {

    public static void main(String[] args) {
        SpringApplication.from(PetclinicApplication::main).with(TestDatabase.class).run(args);
    }
}
