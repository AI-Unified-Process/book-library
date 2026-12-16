-- Test data of UC-003 Return Book. Fixed ids from 921, below the 1000 the sequences start at
-- and clear of the ids of R__uc001_search_catalog.sql and R__uc002_borrow_book.sql. Passwords
-- equal the user names. Alice of R__uc002_borrow_book.sql has no active loan (A1).

INSERT INTO app_user (id, username, password_hash, role)
VALUES (921, 'dora', '$2a$10$uANyd.hVJfJyDJXz4qQrCOi2E6PYDn9xPtAfmgSRRYQD5IVzaVS5K', 'MEMBER')
ON CONFLICT DO NOTHING;

INSERT INTO member (id, user_id, name, email)
VALUES (921, 921, 'Dora Weber', 'dora.weber@example.com')
ON CONFLICT DO NOTHING;

-- Books of their own, with titles and authors no UC-001 search term matches and titles that
-- sort after "Domain-Driven Design", so no value the UC-001 or UC-002 tests expect changes.
--   Specification by Example  1 copy,  on loan to Dora      -> 0 available, 1 after the return
--   User Story Mapping        2 copies, one on loan to Dora -> 1 available, 2 after the return
INSERT INTO book (id, title, author, isbn, copies)
VALUES (921, 'Specification by Example', 'Gojko Adzic', '9781617290084', 1),
       (922, 'User Story Mapping', 'Jeff Patton', '9781491904909', 2)
ON CONFLICT DO NOTHING;

-- Dora: two active loans, listed oldest first, and one returned loan that is history, not an
-- active loan (step 2). BR-002: the active loans of Bob (R__uc002_borrow_book.sql) are not hers.
INSERT INTO loan (id, member_id, book_id, borrowed_at, returned_at)
VALUES (921, 921, 921, TIMESTAMP '2026-09-10 11:00', NULL),
       (922, 921, 922, TIMESTAMP '2026-09-12 17:45', NULL),
       (923, 921, 922, TIMESTAMP '2026-07-01 09:00', TIMESTAMP '2026-07-15 10:30')
ON CONFLICT DO NOTHING;
