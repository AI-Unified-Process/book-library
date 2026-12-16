# Use Case: Borrow Book

## Overview

**Use Case ID:** UC-002  
**Use Case Name:** Borrow Book  
**Primary Actor:** Member  
**Goal:** The member borrows a copy of a book to take it home, and the library knows who has it.  
**Trigger:** The member asks to borrow a book they found in the catalog.  
**Status:** Done  

**Requirements:** [FR-003, NFR-007](../requirements.md)

## Preconditions

- The member is signed in with a user account.
- The member has a member record.

## Main Success Scenario

1. Member selects a book in the catalog and asks to borrow it.
2. System verifies that the book has an available copy (BR-001).
3. System verifies that the member has no active loan of the same book (BR-002).
4. System verifies that the member has fewer than five active loans (BR-003).
5. System records the loan with the member, the book, and the current date and time.
6. System shows the message "You borrowed <title>." and the new available copies of the book.

## Alternative Flows

### A1: No Copy Available

**Trigger:** The book has no available copy (step 2)  
**Flow:**

1. System shows the message "All copies of <title> are on loan."
2. Use case ends.

### A2: Book Already Borrowed

**Trigger:** The member has an active loan of the same book (step 3)  
**Flow:**

1. System shows the message "You already have <title> at home."
2. Use case ends.

### A3: Loan Limit Reached

**Trigger:** The member has five active loans (step 4)  
**Flow:**

1. System shows the message "You have five books at home. Return one before you borrow another."
2. Use case ends.

## Postconditions

### Success Postconditions

- An active loan of the book exists for the member, with the date and time of the borrowing.
- The available copies of the book are one lower than before.

### Failure Postconditions

- No loan is recorded.

## Business Rules

### BR-001: Available Copy

A book can be borrowed only while its available copies are above zero.

### BR-002: One Loan per Book

A member has at most one active loan of the same book.

### BR-003: Loan Limit

A member has at most five active loans at the same time.
