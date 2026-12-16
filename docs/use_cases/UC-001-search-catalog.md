# Use Case: Search Catalog

## Overview

**Use Case ID:** UC-001  
**Use Case Name:** Search Catalog  
**Primary Actor:** Member, Librarian  
**Goal:** Find a book in the catalog by title, author, or ISBN and see how many copies of it are available to borrow now  
**Trigger:** A member or a librarian starts looking for a book in the catalog  
**Status:** Done  

**Requirements:** [FR-001, FR-002, FR-007, NFR-003](../requirements.md)

## Preconditions

- The actor is signed in with a user account.

## Main Success Scenario

1. The actor opens the catalog.
2. The system displays all books of the catalog with the columns Title, Author, ISBN, and Available Copies, sorted by title ascending.
3. The actor enters a search term.
4. The system displays the books that match the search term, with the same columns and in the same order.

## Alternative Flows

### A1: Catalog Is Empty

**Trigger:** The catalog contains no books (step 2)  
**Flow:**

1. The system displays the message "The catalog contains no books yet."
2. Use case ends.

### A2: No Book Matches

**Trigger:** No book matches the search term (step 4)  
**Flow:**

1. The system displays the message "No books match your search." instead of the list.
2. Use case continues at step 3.

### A3: Search Term Cleared

**Trigger:** The actor clears the search term or enters only spaces (step 3)  
**Flow:**

1. The system displays all books of the catalog again, as in step 2 (BR-002).
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The actor sees every book that matches the search term, each with its title, author, ISBN, and number of available copies.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Search Match

A book matches the search term when its title, author, or ISBN contains the search term, ignoring upper and lower case. Spaces before and after the search term are ignored.

### BR-002: Empty Search Term

A search term that is empty or contains only spaces lists all books of the catalog.

### BR-003: Available Copies

The number of available copies of a book is its number of copies minus the number of its active loans. A book without an available copy stays in the list and shows 0.

### BR-004: Sort Order

The books are listed in alphabetical order of their title, ascending, ignoring upper and lower case. Books with the same title are ordered by author, then by ISBN. Titles that differ only in upper and lower case count as the same title, and the author order ignores upper and lower case too.
