-- Test data of UC-001 Search Catalog. Repeatable, so it runs after every versioned migration.
-- Fixed ids below 1000: the sequences start at 1000 and never hand them out. ON CONFLICT DO NOTHING
-- lets the migration run again on a database that already holds the rows.

-- Two members, so a book can have two active loans (BR-003). Their user accounts are only owners of
-- the members; nobody signs in with them, so the password hash is a placeholder that matches no password.
INSERT INTO app_user (id, username, password_hash, role)
VALUES (901, 'uc001-reader-1', 'no-password', 'MEMBER'),
       (902, 'uc001-reader-2', 'no-password', 'MEMBER')
ON CONFLICT DO NOTHING;

INSERT INTO member (id, user_id, name, email)
VALUES (901, 901, 'Uma Reader', 'uma.reader@example.com'),
       (902, 902, 'Ben Reader', 'ben.reader@example.com')
ON CONFLICT DO NOTHING;

-- Inserted out of order on purpose: the expected order of BR-004 (title, then author, then ISBN,
-- case ignored) is neither the insert order nor the id order.
--
-- Expected catalog order (BR-004):
--   1 Clean Code                            Robert C. Martin  9780132350884  copies 3, 1 active + 1 returned loan -> 2
--   2 Domain-Driven Design                  Eric Evans        9780321125217  copies 2, 2 active loans            -> 0
--   3 eXtreme Programming Explained         Kent Beck         9780321278654  copies 1                            -> 1
--   4 Refactoring                           Martin Fowler     9780134757599  copies 4  (same title and author:   -> 4
--   5 Refactoring                           Martin Fowler     9780201485677  copies 1   ISBN decides)            -> 1
--   6 The Pragmatic Programmer              Andrew Hunt       9780201616224  copies 1  (same title: author       -> 1
--   7 The Pragmatic Programmer              David Thomas      9780135957059  copies 2   decides, not the ISBN)   -> 2
--   8 Working Effectively with Legacy Code  Michael Feathers  9780131177055  copies 1                            -> 1
INSERT INTO book (id, title, author, isbn, copies)
VALUES (901, 'Working Effectively with Legacy Code', 'Michael Feathers', '9780131177055', 1),
       (902, 'The Pragmatic Programmer', 'David Thomas', '9780135957059', 2),
       (903, 'Refactoring', 'Martin Fowler', '9780201485677', 1),
       (904, 'eXtreme Programming Explained', 'Kent Beck', '9780321278654', 1),
       (905, 'The Pragmatic Programmer', 'Andrew Hunt', '9780201616224', 1),
       (906, 'Domain-Driven Design', 'Eric Evans', '9780321125217', 2),
       (907, 'Refactoring', 'Martin Fowler', '9780134757599', 4),
       (908, 'Clean Code', 'Robert C. Martin', '9780132350884', 3)
ON CONFLICT DO NOTHING;

-- BR-003: Clean Code has one active and one returned loan (the returned one does not count);
-- Domain-Driven Design has as many active loans as copies, so it shows 0 and stays in the list.
INSERT INTO loan (id, book_id, member_id, borrowed_at, returned_at)
VALUES (901, 908, 901, TIMESTAMP '2026-09-07 10:00:00', NULL),
       (902, 908, 902, TIMESTAMP '2026-08-06 09:30:00', TIMESTAMP '2026-08-20 16:00:00'),
       (903, 906, 901, TIMESTAMP '2026-09-15 14:00:00', NULL),
       (904, 906, 902, TIMESTAMP '2026-09-17 11:15:00', NULL)
ON CONFLICT DO NOTHING;
