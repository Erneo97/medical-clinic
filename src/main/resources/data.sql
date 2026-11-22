-- 1. Konta password default: JavaJ3stSuper!
INSERT INTO users (email, password, role)
VALUES ('user@user.com', '$2a$10$kSU/3mk2auJYm5Q.BQU7bOYAfiz.RuqTUh6ojMCQr50Sf0W5vVtv.', 'NOTHING')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, password, role)
VALUES ('anna.nowak@example.com', '$2a$10$kSU/3mk2auJYm5Q.BQU7bOYAfiz.RuqTUh6ojMCQr50Sf0W5vVtv.', 'PATIENT')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, password, role)
VALUES ('jan.kowalski@example.com', '$2a$10$kSU/3mk2auJYm5Q.BQU7bOYAfiz.RuqTUh6ojMCQr50Sf0W5vVtv.', 'DOCTOR')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, password, role)
VALUES ('mateusz.nowak@admin.com', '$2a$10$kSU/3mk2auJYm5Q.BQU7bOYAfiz.RuqTUh6ojMCQr50Sf0W5vVtv.', 'ADMIN')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, password, role)
VALUES ('admin', '$2a$10$mKJG8sHTmXZB8rVcAesoTOR9OEXi41REvop9J3FlaBStgoRMWiY82', 'ADMIN')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, password, role)
VALUES ('ewa.wisniewska@example.com', '$2a$10$kSU/3mk2auJYm5Q.BQU7bOYAfiz.RuqTUh6ojMCQr50Sf0W5vVtv.', 'PATIENT')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, password, role)
VALUES ('katarzyna.wrobel@example.com', '$2a$10$kSU/3mk2auJYm5Q.BQU7bOYAfiz.RuqTUh6ojMCQr50Sf0W5vVtv.', 'DOCTOR')
    ON CONFLICT DO NOTHING;

-- 2. Pacjenci
INSERT INTO patients (user_id, id_card_no, first_name, last_name, phone_number, birthday)
SELECT u.id, 'ABC123456', 'Anna', 'Nowak', '500100200', DATE '1985-03-12'
FROM users u
WHERE u.email = 'anna.nowak@example.com'
    ON CONFLICT (id_card_no) DO NOTHING;

INSERT INTO patients (user_id, id_card_no, first_name, last_name, phone_number, birthday)
SELECT u.id, 'DEF234567', 'Jan', 'Kowalski', '600300400', DATE '1992-11-05'
FROM users u
WHERE u.email = 'jan.kowalski@example.com'
    ON CONFLICT (id_card_no) DO NOTHING;

INSERT INTO patients (user_id, id_card_no, first_name, last_name, phone_number, birthday)
SELECT u.id, 'GHI345678', 'Ewa', 'Wiśniewska', '432904399', DATE '1978-07-23'
FROM users u
WHERE u.email = 'ewa.wisniewska@example.com'
    ON CONFLICT (id_card_no) DO NOTHING;

INSERT INTO doctors (user_id, first_name, last_name, specialization)
SELECT u.id, 'Katarzyna', 'Wróbel', 'CARDIOLOGIST'
FROM users u
WHERE u.email = 'katarzyna.wrobel@example.com'
    ON CONFLICT DO NOTHING;


INSERT INTO facilities (name, city, zip_code, street, number)
VALUES ('Przychodnia Centrum', 'Łódź', '90-495', 'Piłsudskiego', 23)
    ON CONFLICT DO NOTHING;

INSERT INTO facilities (name, city, zip_code, street, number)
VALUES ('Przychodnia Nowa Huta', 'Warszawa', '40-567', 'Główna', 13)
    ON CONFLICT DO NOTHING;

INSERT INTO visits (starts_at, ends_at, doctor_id, version)
VALUES
    ('2028-11-01 17:00:00', '2028-11-11 17:30:00', 1, 0),
    ('2028-11-01 17:30:00', '2028-11-11 18:00:00', 1, 0),
    ('2028-11-01 18:00:00', '2028-11-11 18:30:00', 1, 0),
    ('2028-11-01 18:30:00', '2028-11-11 19:00:00', 1, 0),
    ('2028-11-01 19:00:00', '2028-11-11 19:30:00', 1, 0),
    ('2028-11-01 19:30:00', '2028-11-11 20:00:00', 1, 0),
    ('2028-11-01 20:00:00', '2028-11-11 20:30:00', 1, 0),
    ('2028-11-01 20:30:00', '2028-11-11 21:00:00', 1, 0),
    ('2028-11-01 21:00:00', '2028-11-11 21:30:00', 1, 0),
    ('2028-11-01 21:30:00', '2028-11-11 22:00:00', 1, 0)
    ON CONFLICT(doctor_id, starts_at) DO NOTHING;