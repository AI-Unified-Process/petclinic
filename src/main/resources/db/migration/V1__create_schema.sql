CREATE TABLE owners
(
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(30)  NOT NULL,
    last_name  VARCHAR(30)  NOT NULL,
    address    VARCHAR(255) NOT NULL,
    city       VARCHAR(80)  NOT NULL,
    telephone  VARCHAR(20)  NOT NULL
);

-- The order of the owner list
CREATE INDEX owners_name_idx ON owners (lower(last_name), lower(first_name), id);

CREATE TABLE pet_types
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE pets
(
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(30) NOT NULL,
    birth_date DATE        NOT NULL,
    type_id    BIGINT      NOT NULL REFERENCES pet_types,
    owner_id   BIGINT      NOT NULL REFERENCES owners
);

-- The pets of one owner have different names, without regard to upper and lower case
CREATE UNIQUE INDEX pets_owner_name_key ON pets (owner_id, lower(name));

CREATE TABLE visits
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_id      BIGINT       NOT NULL REFERENCES pets,
    visit_date  DATE         NOT NULL,
    description VARCHAR(255) NOT NULL
);

-- The order of a pet's visit history
CREATE INDEX visits_pet_idx ON visits (pet_id, visit_date, id);

CREATE TABLE vets
(
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(30) NOT NULL,
    last_name  VARCHAR(30) NOT NULL
);

-- The order of the vet directory
CREATE INDEX vets_name_idx ON vets (lower(last_name), lower(first_name), id);

CREATE TABLE specialties
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE vet_specialties
(
    vet_id       BIGINT NOT NULL REFERENCES vets,
    specialty_id BIGINT NOT NULL REFERENCES specialties,
    PRIMARY KEY (vet_id, specialty_id)
);
