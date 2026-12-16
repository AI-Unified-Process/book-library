# Requirements

Requirements catalog of the Book Library, derived from [`vision.md`](vision.md) and from what the starter project
says about itself: [`architecture.md`](architecture.md), the README, and the `pom.xml`.

## Functional Requirements

| ID     | Title               | User Story                                                                                                                                            | Priority | Status   |
|--------|---------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|----------|----------|
| FR-001 | Search Catalog      | As a member, I want to search the catalog by title, author, or ISBN so that I can find a book without asking the librarian.                          | High     | Verified |
| FR-002 | Show Availability   | As a member, I want to see the number of available copies of each book in the search result so that I know whether I can borrow it now.              | High     | Verified |
| FR-003 | Borrow Book         | As a member, I want to borrow an available copy of a book so that I can take it home.                                                                 | High     | Verified |
| FR-004 | Return Book         | As a member, I want to return a book I borrowed so that the copy is available to other members again.                                                 | High     | Verified |
| FR-005 | My Active Loans     | As a member, I want to see my active loans with the date I borrowed each book so that I know which books I still have.                                | High     | Open     |
| FR-006 | My Loan History     | As a member, I want to see my loan history with the borrow and return date of each loan so that I can look up which books I have read.                | Medium   | Open     |
| FR-007 | Librarian Search    | As a librarian, I want to search the catalog by title, author, or ISBN so that I can help a member find a book.                                       | Medium   | Verified |
| FR-008 | All Active Loans    | As a librarian, I want to see all active loans with the member, the book, and the borrow date so that I know at any time who has which book.         | High     | Open     |
| FR-009 | Add Book            | As a librarian, I want to add a book with title, author, ISBN, and number of copies to the catalog so that members can find and borrow it.           | High     | Open     |
| FR-010 | Edit Book           | As a librarian, I want to change the title, author, ISBN, and number of copies of a book so that the catalog matches the books on the shelf.          | Medium   | Open     |
| FR-011 | Create Member       | As a librarian, I want to create a member with name, email, username, and initial password so that the person can sign in and borrow books.          | High     | Open     |
| FR-012 | Edit Member         | As a librarian, I want to change the name and email of a member so that the member data stays correct.                                                | Medium   | Open     |
| FR-013 | List Members        | As a librarian, I want to see a list of all members with name, email, and username so that I can find the member I want to edit.                     | Medium   | Open     |

## Non-Functional Requirements

| ID      | Title                  | Requirement                                                                                                                                                                         | Category        | Priority | Status   |
|---------|------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------|----------|----------|
| NFR-001 | Search Response Time   | 95% of catalog searches show their result within 1 second, with up to 10,000 books in the catalog.                                                                                  | Performance     | High     | Open     |
| NFR-002 | Concurrent Users       | The system supports 120 signed-in users at the same time without exceeding the response time of NFR-001.                                                                            | Scalability     | Medium   | Open     |
| NFR-003 | Sign-In Required       | Every screen except the sign-in screen requires a signed-in user account; a request without one is redirected to the sign-in screen.                                                | Security        | High     | Verified |
| NFR-004 | Librarian-Only Screens | The screens Active Loans, Manage Catalog, and Manage Members are reachable only by a user account with the role Librarian; any other user account gets an access denied response.  | Security        | High     | Open     |
| NFR-005 | Member-Only Screens    | The screens Borrow Book, Return Book, and My Loans are reachable only by a user account with the role Member; any other user account gets an access denied response.               | Security        | High     | Open     |
| NFR-006 | Password Storage       | Passwords are stored only as a salted one-way hash; no password appears in plain text in the database or in the log files.                                                          | Security        | High     | Open     |
| NFR-007 | Loan Traceability      | 100% of loans record the member, the book, the date and time of borrowing, and, once returned, the date and time of the return.                                                    | Security        | High     | Verified |
| NFR-008 | Up-to-Date Loan View   | The Active Loans screen shows every borrow and return that was saved before the librarian opened or refreshed the screen.                                                           | Performance     | Medium   | Open     |
| NFR-009 | Borrowing Clicks       | A member borrows a book from the search result with at most two clicks (select, confirm).                                                                                           | Usability       | Medium   | Open     |
| NFR-010 | Package Rules          | The package rules of docs/architecture.md are checked by automated architecture tests; every violation fails the build (`./mvnw test`).                                             | Maintainability | Medium   | Open     |

## Constraints

| ID    | Title                   | Constraint                                                                                                                                | Category    | Priority | Status |
|-------|-------------------------|-------------------------------------------------------------------------------------------------------------------------------------------|-------------|----------|--------|
| C-001 | Runtime Platform        | The application runs on Java 25.                                                                                                          | Technical   | High     | Open   |
| C-002 | Application Framework   | The application is built with Spring Boot 4.1.                                                                                            | Technical   | High     | Open   |
| C-003 | UI Framework            | The user interface is built with Vaadin Flow 25 as a server-side web UI.                                                                  | Technical   | High     | Open   |
| C-004 | Data Access             | Data access uses jOOQ.                                                                                                                    | Technical   | High     | Open   |
| C-005 | Database                | Data is stored in PostgreSQL 18.                                                                                                          | Technical   | High     | Open   |
| C-006 | Schema Migrations       | Every database schema change is a versioned Flyway migration.                                                                             | Technical   | High     | Open   |
| C-007 | Existing Authentication | Sign-in uses the Spring Security setup and the `app_user` table of the starter project; `app_user` holds authentication data only.       | Technical   | High     | Open   |
| C-008 | No Payments             | The system handles no payments and no fines.                                                                                              | Business    | High     | Open   |
| C-009 | No Reservations         | The system offers no reservations and no waiting lists.                                                                                   | Business    | High     | Open   |
| C-010 | Single Branch           | The system serves one library with one location; there is no multi-branch support.                                                       | Business    | High     | Open   |
| C-011 | Accounts by Librarian   | Only the librarian creates user accounts; there is no self-service sign-up, no password reset, and no social login.                       | Business    | High     | Open   |
| C-012 | Seeded Accounts         | On first start the system contains one librarian user account (`librarian`) and one member user account (`alice`).                        | Operational | High     | Open   |
