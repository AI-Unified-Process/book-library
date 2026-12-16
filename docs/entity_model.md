# Entity Model

APP_USER (id, username, password_hash, role, created_at) ships with the starter project
and is an external boundary.

## Entity Relationship Diagram

```mermaid
erDiagram
    BOOK ||--o{ LOAN : "is borrowed in"
    MEMBER ||--o{ LOAN : "borrows"
```

### BOOK

A work in the catalog, identified by its ISBN, with the number of copies the library owns.

| Attribute | Description                                             | Data Type | Length/Precision | Validation Rules           |
|-----------|---------------------------------------------------------|-----------|------------------|----------------------------|
| id        | Unique identifier                                       | Long      | 19               | Primary Key, Sequence      |
| title     | Title of the book                                       | String    | 200              | Not Null                   |
| author    | Author of the book; several authors separated by commas | String    | 200              | Not Null                   |
| isbn      | ISBN-13 of the book, 13 digits without hyphens          | String    | 13               | Not Null, Unique           |
| copies    | Number of copies the library owns                       | Integer   | 10               | Not Null, Min: 1, Max: 999 |

#### Constraints

- The isbn consists of exactly 13 digits and ends with a valid ISBN-13 check digit.

### MEMBER

A person who borrows books, linked one-to-one to the user account they sign in with.

| Attribute | Description                           | Data Type | Length/Precision | Validation Rules                            |
|-----------|---------------------------------------|-----------|------------------|---------------------------------------------|
| id        | Unique identifier                     | Long      | 19               | Primary Key, Sequence                       |
| user_id   | User account the member signs in with | Long      | 19               | Not Null, Unique, Foreign Key (APP_USER.id) |
| name      | Full name of the member               | String    | 100              | Not Null                                    |
| email     | Email address of the member           | String    | 100              | Not Null, Unique, Format: Email             |

#### Constraints

- The email contains exactly one @ and no spaces, has at least one character before the @, and has a dot in the part
  after the @.

### LOAN

The record that a member borrowed one copy of a book, with the date and time of borrowing
and, once returned, of the return.

| Attribute   | Description                                                         | Data Type | Length/Precision | Validation Rules                  |
|-------------|---------------------------------------------------------------------|-----------|------------------|-----------------------------------|
| id          | Unique identifier                                                   | Long      | 19               | Primary Key, Sequence             |
| book_id     | Book of which one copy is borrowed                                  | Long      | 19               | Not Null, Foreign Key (BOOK.id)   |
| member_id   | Member who borrowed the copy                                        | Long      | 19               | Not Null, Foreign Key (MEMBER.id) |
| borrowed_at | Date and time the copy was borrowed                                 | DateTime  | -                | Not Null                          |
| returned_at | Date and time the copy was returned; empty while the loan is active | DateTime  | -                | Optional                          |

#### Constraints

- returned_at must not be before borrowed_at.
- The number of active loans (returned_at empty) of a book must not exceed the book's copies.
- A member has at most one active loan of the same book (member_id, book_id are unique
  together among the loans whose returned_at is empty).
