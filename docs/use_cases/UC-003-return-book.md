# Use Case: Return Book

## Overview

**Use Case ID:** UC-003  
**Use Case Name:** Return Book  
**Primary Actor:** Member  
**Goal:** The member returns a book they borrowed, so that the loan ends and the copy is available to other members again.  
**Trigger:** The member brings a borrowed book back to the library and asks to return it.  
**Status:** Done  

**Requirements:** [FR-004, NFR-007](../requirements.md)

## Preconditions

- The member is signed in with a user account.

## Main Success Scenario

1. Member asks to return a book.
2. System shows the active loans of the member, each with the title and author of the book and the date and time of the borrowing (BR-002).
3. Member selects a book from their active loans and asks to return it.
4. System records the current date and time as the return of the loan.
5. System shows the message "You returned <title>." and the active loans of the member without the returned book.

## Alternative Flows

### A1: No active loan

**Trigger:** The member has no active loan (step 2)  
**Flow:**

1. System shows the message "You have no books at home."
2. Use case ends.

## Postconditions

### Success Postconditions

- The loan is no longer active. It stays in the system as history, with the date and time of the borrowing and of the return.
- The available copies of the book are one higher than before.

### Failure Postconditions

- No loan is changed.

## Business Rules

### BR-001: Borrowing After a Return

After the return, the member can borrow the book again, within the loan limit of UC-002 BR-003.

### BR-002: Own loans only

A member returns only their own active loans. Nobody else records the return of a loan.
