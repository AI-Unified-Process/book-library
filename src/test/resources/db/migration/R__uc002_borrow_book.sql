-- Test data of UC-002 Borrow Book. Fixed ids from 911, below the 1000 the sequences start
-- at and clear of the ids of R__uc001_search_catalog.sql. Passwords equal the user names.
-- alice is also seeded by SecuritySeed at startup; this migration runs first, so it inserts her
-- itself, and SecuritySeed finds her by her user name and leaves her alone.
INSERT INTO app_user (id, username, password_hash, role)
VALUES (911, 'alice', '$2a$10$S4aK3iO9WNgH5.vdJ8N8GOJyNu8WNl6NPougqxUqG6vlVYLF4Z2/K', 'MEMBER'),
       (912, 'bob', '$2a$10$.j0mRzMb19I58sgULlWLl.yoxh/vUuZCWGIPZT.1L0wBC2KZpwH22', 'MEMBER'),
       (913, 'carla', '$2a$10$rroWLvkiGN673M2WJWXyqObLnRJb6IgURrax2v23gbPRsPFjcPjUC', 'MEMBER')
ON CONFLICT DO NOTHING;

-- Alice: no active loan (main success scenario, A1 with Domain-Driven Design of the UC-001 data).
INSERT INTO member (id, user_id, name, email)
VALUES (911, 911, 'Alice Keller', 'alice.keller@example.com'),
       (912, 912, 'Bob Meier', 'bob.meier@example.com'),
       (913, 913, 'Carla Rossi', 'carla.rossi@example.com')
ON CONFLICT DO NOTHING;

-- Books of their own, so the loans below change no value the UC-001 tests expect.
-- Each has 2 copies, so a book with one active loan still has an available copy.
INSERT INTO book (id, title, author, isbn, copies)
VALUES (911, 'Effective Java', 'Joshua Bloch', '9780134685991', 2),
       (912, 'Growing Object-Oriented Software, Guided by Tests', 'Steve Freeman', '9780321503626', 2),
       (913, 'Java Concurrency in Practice', 'Brian Goetz', '9780321349606', 2),
       (914, 'Release It!', 'Michael T. Nygard', '9781680502398', 2),
       (915, 'Test-Driven Development', 'Kent Beck', '9780321146533', 2),
       (916, 'The Mythical Man-Month', 'Frederick P. Brooks', '9780201835953', 2)
ON CONFLICT DO NOTHING;

-- Bob: five active loans (BR-003 reached). Carla: one active loan, of The Mythical Man-Month (BR-002).
INSERT INTO loan (id, member_id, book_id, borrowed_at)
VALUES (911, 912, 911, TIMESTAMP '2026-09-07 10:00'),
       (912, 912, 912, TIMESTAMP '2026-09-07 10:05'),
       (913, 912, 913, TIMESTAMP '2026-09-08 15:20'),
       (914, 912, 914, TIMESTAMP '2026-09-08 15:25'),
       (915, 912, 915, TIMESTAMP '2026-09-08 15:30'),
       (916, 913, 916, TIMESTAMP '2026-09-09 09:30')
ON CONFLICT DO NOTHING;
