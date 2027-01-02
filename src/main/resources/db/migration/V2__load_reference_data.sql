INSERT INTO pet_types (name)
VALUES ('bird'),
       ('cat'),
       ('dog'),
       ('hamster'),
       ('lizard'),
       ('snake');

INSERT INTO specialties (name)
VALUES ('dentistry'),
       ('radiology'),
       ('surgery');

INSERT INTO vets (first_name, last_name)
VALUES ('James', 'Carter'),
       ('Linda', 'Douglas'),
       ('Sharon', 'Jenkins'),
       ('Helen', 'Leary'),
       ('Rafael', 'Ortega'),
       ('Henry', 'Stevens');

INSERT INTO vet_specialties (vet_id, specialty_id)
SELECT vets.id, specialties.id
FROM (VALUES ('Linda', 'Douglas', 'dentistry'),
             ('Linda', 'Douglas', 'surgery'),
             ('Helen', 'Leary', 'radiology'),
             ('Rafael', 'Ortega', 'surgery'),
             ('Henry', 'Stevens', 'radiology')) AS held (first_name, last_name, specialty)
         JOIN vets USING (first_name, last_name)
         JOIN specialties ON specialties.name = held.specialty;
