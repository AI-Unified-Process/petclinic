# PetClinic: Gherkin derived from the requirements

This branch is an experiment for the question "Is Gherkin SDD level 3?". It
holds only specifications. There is no application code.

Both ways start from the same requirements:

| Way | Steps |
| --- | --- |
| AI Unified Process (branch `start`) | requirements -> use cases and entity model |
| This branch | requirements -> Gherkin features |

- [`docs/vision.md`](docs/vision.md) and [`docs/requirements.md`](docs/requirements.md): the input.
  They come from `main`. References to use cases and to the entity model are removed or reworded.
- [`docs/features/`](docs/features): the features, derived from these two documents only.
- [`DERIVATION_NOTES.md`](DERIVATION_NOTES.md): every assumption, and the gaps in the requirements.

Removed because they belong to the way with use cases: use cases, use case
diagram, entity model, test cases, business processes, the architecture
documents that refer to them, and the application built from them. All of this is
still on `main`.

The features are derived with AI and are not reviewed. They have valid Gherkin
syntax, but there are no step definitions, so nobody has run them.
