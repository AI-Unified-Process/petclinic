-- The clinic's reference data (C-011) and the sample customers of Spring PetClinic (C-009).

INSERT INTO specialties (name)
VALUES ('radiology'),
       ('surgery'),
       ('dentistry');

INSERT INTO vets (first_name, last_name)
VALUES ('James', 'Carter'),
       ('Helen', 'Leary'),
       ('Linda', 'Douglas'),
       ('Rafael', 'Ortega'),
       ('Henry', 'Stevens'),
       ('Sharon', 'Jenkins');

INSERT INTO vet_specialties (vet_id, specialty_id)
SELECT v.id, s.id
FROM (VALUES ('Leary', 'radiology'),
             ('Douglas', 'surgery'),
             ('Douglas', 'dentistry'),
             ('Ortega', 'surgery'),
             ('Stevens', 'radiology')) AS d (last_name, specialty)
         JOIN vets v ON v.last_name = d.last_name
         JOIN specialties s ON s.name = d.specialty;

INSERT INTO types (name)
VALUES ('cat'),
       ('dog'),
       ('lizard'),
       ('snake'),
       ('bird'),
       ('hamster');

INSERT INTO owners (first_name, last_name, address, city, telephone)
VALUES ('George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023'),
       ('Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749'),
       ('Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763'),
       ('Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198'),
       ('Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765'),
       ('Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654'),
       ('Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387'),
       ('Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683'),
       ('David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435'),
       ('Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487');

INSERT INTO pets (name, birth_date, type_id, owner_id)
SELECT d.name, d.birth_date::date, t.id, o.id
FROM (VALUES (1, 'Leo', '2000-09-07', 'cat', 'George', 'Franklin'),
             (2, 'Basil', '2002-08-06', 'hamster', 'Betty', 'Davis'),
             (3, 'Rosy', '2001-04-17', 'dog', 'Eduardo', 'Rodriquez'),
             (4, 'Jewel', '2000-03-07', 'dog', 'Eduardo', 'Rodriquez'),
             (5, 'Iggy', '2000-11-30', 'lizard', 'Harold', 'Davis'),
             (6, 'George', '2000-01-20', 'snake', 'Peter', 'McTavish'),
             (7, 'Samantha', '1995-09-04', 'cat', 'Jean', 'Coleman'),
             (8, 'Max', '1995-09-04', 'cat', 'Jean', 'Coleman'),
             (9, 'Lucky', '1999-08-06', 'bird', 'Jeff', 'Black'),
             (10, 'Mulligan', '1997-02-24', 'dog', 'Maria', 'Escobito'),
             (11, 'Freddy', '2000-03-09', 'bird', 'David', 'Schroeder'),
             (12, 'Lucky', '2000-06-24', 'dog', 'Carlos', 'Estaban'),
             (13, 'Sly', '2002-06-08', 'cat', 'Carlos', 'Estaban'))
         AS d (position, name, birth_date, type, first_name, last_name)
         JOIN types t ON t.name = d.type
         JOIN owners o ON o.first_name = d.first_name AND o.last_name = d.last_name
ORDER BY d.position;

INSERT INTO visits (visit_date, description, pet_id)
SELECT d.visit_date::date, d.description, p.id
FROM (VALUES (1, 'Samantha', '2010-03-04', 'rabies shot'),
             (2, 'Max', '2011-03-04', 'rabies shot'),
             (3, 'Max', '2009-06-04', 'neutered'),
             (4, 'Samantha', '2008-09-04', 'spayed')) AS d (position, pet, visit_date, description)
         JOIN pets p ON p.name = d.pet
ORDER BY d.position;
