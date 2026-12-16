# Test Case: No Loan

## Overview

**ID:** TC-002  
**Goal:** A member finds a book whose copies are all on loan and tries to borrow it, verifying that the journey ends without a loan and the availability of the book is unchanged.  
**Priority:** Medium  
**Status:** Automated  
**Process:** [BP-001 Book Loan](../processes/BP-001-book-loan.bpmn) — Book wanted → Search Catalog → Borrow Book → Loan recorded? no → No loan

## Roles

- Member (searches the catalog and tries to borrow the book)

## Preconditions

- The member "Alice Keller" with the user account alice exists and has no active loan (test data R__uc002_borrow_book.sql).
- The book "Domain-Driven Design" by Eric Evans with 2 copies exists, and both copies are on loan to other members (test data R__uc001_search_catalog.sql). This forces "Loan recorded? no".
- The member is signed in as alice.

## Flow

| Step | Name           | Description                                                                                     | Test Data            | Use Case                                        |
|------|----------------|-------------------------------------------------------------------------------------------------|----------------------|-------------------------------------------------|
| 1    | Search book    | The member searches the catalog for the book                                                    | Domain-Driven        | [UC-001](../use_cases/UC-001-search-catalog.md) |
| 2    | Borrow book    | The member tries to borrow the book found in step 1                                             | Domain-Driven Design | [UC-002](../use_cases/UC-002-borrow-book.md)    |
| 3    | Verify no loan | The message "All copies of Domain-Driven Design are on loan." is shown                          | -                    | -                                               |

## Validation

1. **Available copies**: The catalog still shows "Domain-Driven Design" by Eric Evans with 0 available copies.

## Postconditions

- The journey records no loan; it leaves no data behind.
- The seeded member, book, and loans remain untouched.
