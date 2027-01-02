package ai.unifiedprocess.petclinic;

import ai.unifiedprocess.petclinic.support.TestDatabase;
import org.springframework.boot.SpringApplication;

/** Starts the application with a PostgreSQL of its own: {@code ./mvnw spring-boot:test-run}. */
class TestPetclinicApplication {

    static void main(String[] args) {
        SpringApplication.from(PetclinicApplication::main).with(TestDatabase.class).run(args);
    }
}
