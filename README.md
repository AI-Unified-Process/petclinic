# PetClinic: Gherkin derived from the requirements

This branch is an experiment for the question "Is Gherkin SDD level 3?". The
features are derived from the requirements, and the application is generated from
the features. The original application on `main` was not used.

Both ways start from the same requirements:

| Way | Steps |
| --- | --- |
| AI Unified Process (branch `start`) | requirements -> use cases and entity model |
| This branch | requirements -> Gherkin features -> code |

- [`docs/vision.md`](docs/vision.md) and [`docs/requirements.md`](docs/requirements.md): the input.
  They come from `main`. References to use cases and to the entity model are removed or reworded.
- [`docs/features/`](docs/features): the features, derived from these two documents only.
- [`DERIVATION_NOTES.md`](DERIVATION_NOTES.md): every assumption, and the gaps in the requirements.
- [`GENERATOR_NOTES.md`](GENERATOR_NOTES.md): every decision that the features do not make, and what is checked only partly.

## Run

Java 25 and Docker are necessary.

```bash
./mvnw spring-boot:test-run   # the application, without owners at the start
./mvnw verify                 # 253 scenario runs and the architecture tests
```

Removed because they belong to the way with use cases: use cases, use case
diagram, entity model, test cases, business processes, the architecture
documents that refer to them, and the application built from them. All of this is
still on `main`.

The features and the code are written by AI and are not reviewed by a person.
