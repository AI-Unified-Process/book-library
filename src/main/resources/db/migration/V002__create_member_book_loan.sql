-- member, book, and loan of docs/entity_model.md, each complete with every attribute and constraint
-- of the entity model. The sequences start at 1000, as app_user_seq does.

CREATE SEQUENCE member_seq START WITH 1000 INCREMENT BY 1;

CREATE TABLE member
(
    id      BIGINT       DEFAULT nextval('member_seq') PRIMARY KEY,
    user_id BIGINT       NOT NULL,
    name    VARCHAR(100) NOT NULL,
    email   VARCHAR(100) NOT NULL,
    CONSTRAINT member_user_id_fk FOREIGN KEY (user_id) REFERENCES app_user (id),
    CONSTRAINT member_user_id_uk UNIQUE (user_id),
    CONSTRAINT member_email_uk UNIQUE (email),
    -- Exactly one @, no spaces, at least one character before the @, and a dot after the @.
    CONSTRAINT member_email_ck CHECK (email ~ '^[^@[:space:]]+@[^@[:space:]]*\.[^@[:space:]]*$')
);

CREATE SEQUENCE book_seq START WITH 1000 INCREMENT BY 1;

CREATE TABLE book
(
    id     BIGINT       DEFAULT nextval('book_seq') PRIMARY KEY,
    title  VARCHAR(200) NOT NULL,
    author VARCHAR(200) NOT NULL,
    isbn   VARCHAR(13)  NOT NULL,
    copies INTEGER      NOT NULL,
    CONSTRAINT book_isbn_uk UNIQUE (isbn),
    CONSTRAINT book_copies_ck CHECK (copies BETWEEN 1 AND 999),
    -- Exactly 13 digits ending with a valid ISBN-13 check digit (weights 1 and 3, sum divisible by 10).
    CONSTRAINT book_isbn_ck CHECK (
        CASE
            WHEN isbn ~ '^[0-9]{13}$' THEN
                (substr(isbn, 1, 1)::INTEGER + 3 * substr(isbn, 2, 1)::INTEGER
                    + substr(isbn, 3, 1)::INTEGER + 3 * substr(isbn, 4, 1)::INTEGER
                    + substr(isbn, 5, 1)::INTEGER + 3 * substr(isbn, 6, 1)::INTEGER
                    + substr(isbn, 7, 1)::INTEGER + 3 * substr(isbn, 8, 1)::INTEGER
                    + substr(isbn, 9, 1)::INTEGER + 3 * substr(isbn, 10, 1)::INTEGER
                    + substr(isbn, 11, 1)::INTEGER + 3 * substr(isbn, 12, 1)::INTEGER
                    + substr(isbn, 13, 1)::INTEGER) % 10 = 0
            ELSE FALSE
            END)
);

CREATE SEQUENCE loan_seq START WITH 1000 INCREMENT BY 1;

CREATE TABLE loan
(
    id          BIGINT    DEFAULT nextval('loan_seq') PRIMARY KEY,
    book_id     BIGINT    NOT NULL,
    member_id   BIGINT    NOT NULL,
    borrowed_at TIMESTAMP NOT NULL,
    returned_at TIMESTAMP,
    CONSTRAINT loan_book_id_fk FOREIGN KEY (book_id) REFERENCES book (id),
    CONSTRAINT loan_member_id_fk FOREIGN KEY (member_id) REFERENCES member (id),
    CONSTRAINT loan_returned_at_ck CHECK (returned_at IS NULL OR returned_at >= borrowed_at)
);

-- A member has at most one active loan of the same book.
CREATE UNIQUE INDEX loan_member_id_book_id_uk ON loan (member_id, book_id) WHERE returned_at IS NULL;

-- Counting the active loans of a book (available copies) reads by book.
CREATE INDEX loan_book_id_idx ON loan (book_id) WHERE returned_at IS NULL;

-- The number of active loans of a book must not exceed the book's copies. Checked on every
-- loan that is or becomes active and on every change of a book's copies; the book row is
-- locked first, so two concurrent loans of the last copy cannot both pass.
CREATE FUNCTION loan_active_loans_within_copies() RETURNS TRIGGER
    LANGUAGE plpgsql AS
$$
DECLARE
    book_copies  INTEGER;
    active_loans INTEGER;
BEGIN
    SELECT copies INTO book_copies FROM book WHERE id = NEW.book_id FOR UPDATE;
    SELECT count(*) INTO active_loans FROM loan WHERE book_id = NEW.book_id AND returned_at IS NULL;
    IF active_loans > book_copies THEN
        RAISE EXCEPTION 'The active loans of book % exceed its % copies', NEW.book_id, book_copies
            USING ERRCODE = 'check_violation', CONSTRAINT = 'loan_active_loans_ck';
    END IF;
    RETURN NULL;
END;
$$;

CREATE CONSTRAINT TRIGGER loan_active_loans_ck
    AFTER INSERT OR UPDATE OF book_id, returned_at
    ON loan
    FOR EACH ROW
    WHEN (NEW.returned_at IS NULL)
EXECUTE FUNCTION loan_active_loans_within_copies();

CREATE FUNCTION book_copies_cover_active_loans() RETURNS TRIGGER
    LANGUAGE plpgsql AS
$$
DECLARE
    active_loans INTEGER;
BEGIN
    SELECT count(*) INTO active_loans FROM loan WHERE book_id = NEW.id AND returned_at IS NULL;
    IF active_loans > NEW.copies THEN
        RAISE EXCEPTION 'Book % has % active loans, more than its % copies', NEW.id, active_loans, NEW.copies
            USING ERRCODE = 'check_violation', CONSTRAINT = 'book_copies_active_loans_ck';
    END IF;
    RETURN NULL;
END;
$$;

CREATE CONSTRAINT TRIGGER book_copies_active_loans_ck
    AFTER UPDATE OF copies
    ON book
    FOR EACH ROW
EXECUTE FUNCTION book_copies_cover_active_loans();
