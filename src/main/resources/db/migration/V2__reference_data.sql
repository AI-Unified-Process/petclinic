-- The clinic's reference data (C-011) and the sample customers of the Spring PetClinic (C-009).

insert into types (name)
values ('cat'), ('dog'), ('lizard'), ('snake'), ('bird'), ('hamster');

insert into specialties (name)
values ('radiology'), ('surgery'), ('dentistry');

insert into vets (first_name, last_name)
values ('James', 'Carter'),
       ('Helen', 'Leary'),
       ('Linda', 'Douglas'),
       ('Rafael', 'Ortega'),
       ('Henry', 'Stevens'),
       ('Sharon', 'Jenkins');

insert into vet_specialties (vet_id, specialty_id)
select v.id, s.id
from (values ('Leary', 'radiology'),
             ('Douglas', 'surgery'),
             ('Douglas', 'dentistry'),
             ('Ortega', 'surgery'),
             ('Stevens', 'radiology')) as holds (last_name, specialty)
         join vets v on v.last_name = holds.last_name
         join specialties s on s.name = holds.specialty;

insert into owners (first_name, last_name, address, city, telephone)
values ('George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023'),
       ('Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749'),
       ('Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763'),
       ('Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198'),
       ('Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765'),
       ('Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654'),
       ('Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387'),
       ('Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683'),
       ('David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435'),
       ('Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487');

insert into pets (name, birth_date, type_id, owner_id)
select p.name, p.birth_date, t.id, o.id
from (values ('Leo', date '2000-09-07', 'cat', 'George', 'Franklin'),
             ('Basil', date '2002-08-06', 'hamster', 'Betty', 'Davis'),
             ('Jewel', date '2000-03-07', 'dog', 'Eduardo', 'Rodriquez'),
             ('Rosy', date '2001-04-17', 'dog', 'Eduardo', 'Rodriquez'),
             ('Iggy', date '2000-11-30', 'lizard', 'Harold', 'Davis'),
             ('George', date '2000-01-20', 'snake', 'Peter', 'McTavish'),
             ('Samantha', date '1995-09-04', 'cat', 'Jean', 'Coleman'),
             ('Max', date '1995-09-04', 'cat', 'Jean', 'Coleman'),
             ('Lucky', date '1999-08-06', 'bird', 'Jeff', 'Black'),
             ('Mulligan', date '1997-02-24', 'dog', 'Maria', 'Escobito'),
             ('Freddy', date '2000-03-09', 'bird', 'David', 'Schroeder'),
             ('Lucky', date '2000-06-24', 'dog', 'Carlos', 'Estaban'),
             ('Sly', date '2002-06-08', 'cat', 'Carlos', 'Estaban'))
         as p (name, birth_date, type, first_name, last_name)
         join types t on t.name = p.type
         join owners o on o.first_name = p.first_name and o.last_name = p.last_name;

insert into visits (visit_date, description, pet_id)
select v.visit_date, v.description, p.id
from (values (date '2011-03-04', 'rabies shot'),
             (date '2009-06-04', 'neutered')) as v (visit_date, description)
         join pets p on p.name = 'Max';
