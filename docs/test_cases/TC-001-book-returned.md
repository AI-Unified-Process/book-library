# Test Case: Book Returned

## Overview

**ID:** TC-001  
**Goal:** A member finds a book, borrows a copy, and returns it, verifying that the loan created by the borrowing is the loan completed by the return.  
**Priority:** Critical  
**Status:** Automated  
**Process:** [BP-001 Book Loan](../processes/BP-001-book-loan.bpmn) — Book wanted → Search Catalog → Borrow Book → Loan recorded? yes → Book brought back → Return Book → Book returned

## Roles

- Member (searches, borrows, and returns the book)

## Preconditions

- The member "Alice Keller" with the user account alice exists and has no active loan (test data R__uc002_borrow_book.sql). This forces "Loan recorded? yes".
- The book "The Pragmatic Programmer" by David Thomas with 2 copies exists, none of them on loan (test data R__uc001_search_catalog.sql). The edition by Andrew Hunt with 1 copy exists too; the journey uses the one by David Thomas.
- The member is signed in as alice.

## Flow

| Step | Name          | Description                                                                         | Test Data                | Use Case                                        |
|------|---------------|-------------------------------------------------------------------------------------|--------------------------|-------------------------------------------------|
| 1    | Search book   | The member searches the catalog for the book                                        | Pragmatic                | [UC-001](../use_cases/UC-001-search-catalog.md) |
| 2    | Verify copies | The book by David Thomas is shown with 2 available copies                           | -                        | -                                               |
| 3    | Borrow book   | The member borrows the book by David Thomas found in step 1                         | The Pragmatic Programmer | [UC-002](../use_cases/UC-002-borrow-book.md)    |
| 4    | Verify loan   | The message "You borrowed The Pragmatic Programmer." and 1 available copy are shown | -                        | -                                               |
| 5    | Return book   | The member returns the book borrowed in step 3                                      | The Pragmatic Programmer | [UC-003](../use_cases/UC-003-return-book.md)    |
| 6    | Verify return | The message "You returned The Pragmatic Programmer." is shown                       | -                        | -                                               |

## Validation

1. **Available copies**: The catalog shows "The Pragmatic Programmer" by David Thomas with 2 available copies again.
2. **Active loans**: The active loans of alice in the return view (UC-003 Return Book) no longer list "The Pragmatic Programmer".

## Postconditions

- One returned loan of "Alice Keller" for "The Pragmatic Programmer" by David Thomas exists, with the date and time of the borrowing and of the return.
- The seeded member and book remain untouched.
