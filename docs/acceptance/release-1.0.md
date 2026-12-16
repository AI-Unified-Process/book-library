# Acceptance Protocol: release-1.0

**Round:** release-1.0  
**Created:** 2026-11-23  
**Status:** Closed  
**Closed:** 2026-11-27  
**Accepted:** UC-001, UC-002, UC-003  
**Environment:** Test server of the library, build 1.0.0-rc.1, books and members entered by the librarian  

Results: `Pass`, `Fail`, or `Blocked`; empty means not run yet. A `Fail` or `Blocked` needs a remark.

## TC-001: Book Returned

**Test case:** [TC-001](../test_cases/TC-001-book-returned.md)  
**Use cases:** [UC-001](../use_cases/UC-001-search-catalog.md), [UC-002](../use_cases/UC-002-borrow-book.md), [UC-003](../use_cases/UC-003-return-book.md)  
**Preconditions:** The member "Alice Keller" with the user account alice exists and has no active loan. The book "The Pragmatic Programmer" by David Thomas with 2 copies exists, none of them on loan. The edition by Andrew Hunt with 1 copy exists too; the journey uses the one by David Thomas. The member is signed in as alice.

| #  | Check                          | Expected                                                                                        | Test data                | Use case | Result | Tester     | Date       | Remark |
|----|--------------------------------|-------------------------------------------------------------------------------------------------|--------------------------|----------|--------|------------|------------|--------|
| 1  | Step 1: Search book            | The member searches the catalog for the book                                                    | Pragmatic                | UC-001   | Pass   | L. Steiner | 2026-11-25 |        |
| 2  | Step 2: Verify copies          | The book by David Thomas is shown with 2 available copies                                       | -                        | -        | Pass   | L. Steiner | 2026-11-25 |        |
| 3  | Step 3: Borrow book            | The member borrows the book by David Thomas found in step 1                                     | The Pragmatic Programmer | UC-002   | Pass   | L. Steiner | 2026-11-25 |        |
| 4  | Step 4: Verify loan            | The message "You borrowed The Pragmatic Programmer." and 1 available copy are shown             | -                        | -        | Pass   | L. Steiner | 2026-11-25 |        |
| 5  | Step 5: Return book            | The member returns the book borrowed in step 3                                                  | The Pragmatic Programmer | UC-003   | Pass   | L. Steiner | 2026-11-25 |        |
| 6  | Step 6: Verify return          | The message "You returned The Pragmatic Programmer." is shown                                   | -                        | -        | Pass   | L. Steiner | 2026-11-25 |        |
| V1 | Validation 1: Available copies | The catalog shows "The Pragmatic Programmer" by David Thomas with 2 available copies again      | -                        | -        | Pass   | L. Steiner | 2026-11-25 |        |
| V2 | Validation 2: Active loans     | The active loans of alice in the return view (UC-003) no longer list "The Pragmatic Programmer" | -                        | -        | Pass   | L. Steiner | 2026-11-25 |        |

## TC-002: No Loan

**Test case:** [TC-002](../test_cases/TC-002-no-loan.md)  
**Use cases:** [UC-001](../use_cases/UC-001-search-catalog.md), [UC-002](../use_cases/UC-002-borrow-book.md)  
**Preconditions:** The member "Alice Keller" with the user account alice exists and has no active loan. The book "Domain-Driven Design" by Eric Evans with 2 copies exists, and both copies are on loan to other members. The member is signed in as alice.

| #  | Check                          | Expected                                                                             | Test data            | Use case | Result | Tester     | Date       | Remark |
|----|--------------------------------|--------------------------------------------------------------------------------------|----------------------|----------|--------|------------|------------|--------|
| 1  | Step 1: Search book            | The member searches the catalog for the book                                         | Domain-Driven        | UC-001   | Pass   | L. Steiner | 2026-11-26 |        |
| 2  | Step 2: Borrow book            | The member tries to borrow the book found in step 1                                  | Domain-Driven Design | UC-002   | Pass   | L. Steiner | 2026-11-26 |        |
| 3  | Step 3: Verify no loan         | The message "All copies of Domain-Driven Design are on loan." is shown               | -                    | -        | Pass   | L. Steiner | 2026-11-26 |        |
| V1 | Validation 1: Available copies | The catalog still shows "Domain-Driven Design" by Eric Evans with 0 available copies | -                    | -        | Pass   | L. Steiner | 2026-11-26 |        |
