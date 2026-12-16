# Release Notes

## 1.0.0 — 2026-11-30

First release.

### New

- **Search Catalog** — Find a book by its title, its author, or its ISBN, and see right
  away how many copies are available. Members and librarians can search. (UC-001)
- **Borrow Book** — Borrow an available book to take it home. You can have up to five
  books at home at the same time, and one copy of each book. (UC-002)
- **Return Book** — Return a book you borrowed, so that other members can borrow it.
  The library keeps the loan in its history. (UC-003)

### Requirements delivered

| ID      | Requirement                                                                                                                             |
|---------|-----------------------------------------------------------------------------------------------------------------------------------------|
| FR-001  | As a member, I want to search the catalog by title, author, or ISBN so that I can find a book without asking the librarian.             |
| FR-002  | As a member, I want to see the number of available copies of each book in the search result so that I know whether I can borrow it now. |
| FR-003  | As a member, I want to borrow an available copy of a book so that I can take it home.                                                   |
| FR-004  | As a member, I want to return a book I borrowed so that the copy is available to other members again.                                   |
| FR-007  | As a librarian, I want to search the catalog by title, author, or ISBN so that I can help a member find a book.                         |
| NFR-003 | Every screen except the sign-in screen requires a signed-in user account; a request without one is redirected to the sign-in screen.    |
| NFR-007 | 100% of loans record the member, the book, the date and time of borrowing, and, once returned, the date and time of the return.         |
