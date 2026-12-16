# Open Questions

Questions about the specification that the specification does not answer yet. A question is `Resolved` only when
the answer is in the specification itself; **Resolved in** names where. Resolved and withdrawn questions stay as
history.

## OQ-001: By which fields can the catalog be searched?

**Element:** FR-001  
**Raised by:** /requirements, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** The catalog is searched by title, author, or ISBN; FR-007 uses the same fields for the librarian.  

The vision says that members search the catalog, but it names no search fields. Readings: (a) title, author, or
ISBN, the data a member can read on the book itself; (b) title only; (c) further fields such as a subject.

## OQ-002: How many users must the system serve at the same time?

**Element:** NFR-002  
**Raised by:** /requirements, 2026-10-11  
**Blocking:** No  
**Status:** Resolved  
**Assigned to:** R. Brunner  
**Assumed:** 50 signed-in users at the same time, within the response time of NFR-001.  

The vision targets small school, club, and community libraries but names no number of users. 50 is a generous
upper bound for one small library with one librarian.

**Answer:** Up to 120 users at the same time. At lunch time, up to 120 students are in the
library and most of them search the catalog on their phones.  
**Answered by:** R. Brunner, 2026-10-14  
**Resolved in:** NFR-002  

## OQ-003: Must the Active Loans screen update itself, or is a refresh enough?

**Element:** NFR-008  
**Raised by:** /requirements, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** The screen shows every borrow and return saved before the librarian opened or refreshed it; no automatic push update.  

The vision asks for "a real time view of all loans". Readings: (a) current data on open or refresh; (b) the screen
updates itself while open (server push). (a) keeps the system small, as the vision's goals ask.

## OQ-004: How many clicks may borrowing a book take?

**Element:** NFR-009  
**Raised by:** /requirements, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** A member borrows a book from the search result with at most two clicks (select, confirm).  

The vision asks to make borrowing quick but gives no number, and "quick" cannot be tested. Two clicks, select and
confirm, are the fewest a borrowing with a confirmation needs.

## OQ-005: Can a book have more than one author?

**Element:** Entity: BOOK.author  
**Raised by:** /entity-model, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** One String attribute of 200 characters; several authors are separated by commas. There is no AUTHOR entity.  

Nobody manages authors, nobody browses by author, and the search works on text (FR-001, FR-007). Readings: (a) one
text attribute, authors separated by commas; (b) an AUTHOR entity linked to BOOK, many to many.

## OQ-006: Does a member have one name or a first and a last name?

**Element:** Entity: MEMBER.name  
**Raised by:** /entity-model, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** One full name attribute of 100 characters.  

FR-011 and FR-012 speak of the name of a member. Readings: (a) one full name; (b) first_name and last_name, needed
when the librarian sorts or searches the members by last name.

## OQ-007: Does a book need a mark for "withdrawn"?

**Element:** Entity: BOOK  
**Raised by:** /entity-model, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** No. The model has no withdrawn attribute; a book stays in the catalog and in the search with all its loans.  

The catalog has no removal of books (FR-009 and FR-010 only add and edit), and BOOK.copies is at least 1. A book
whose last copy is lost still shows up in the search. Readings: (a) no mark, the book stays as it is; (b) a book is
marked as withdrawn, hidden from the search, and keeps its loans.

## OQ-008: Does a member need a member number?

**Element:** Entity: MEMBER  
**Raised by:** /entity-model, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** No. The email, which no two members share, tells two members apart; the model has no member number.  

No requirement names a member number. Readings: (a) no number, the email and the username of the user account
tell members apart; (b) a member number, for example one printed on a library card.

## OQ-009: What is the maximum length of a book title?

**Element:** Entity: BOOK.title  
**Raised by:** /entity-model, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** 200 characters.  

No requirement gives a length. 200 characters hold almost every title; a subtitle that does not fit is cut.

## OQ-010: What is the maximum length of a member's email address?

**Element:** Entity: MEMBER.email  
**Raised by:** /entity-model, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** 100 characters.  

No requirement gives a length. 100 characters hold the email addresses of the members of a small library.

## OQ-011: How does a search term match a book?

**Element:** UC-001 BR-001  
**Raised by:** /use-case-spec, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** A book matches when its title, author, or ISBN contains the search term anywhere, ignoring upper and lower case; spaces before and after the term are ignored.  

FR-001 and FR-007 name the fields but not how a term matches them. Readings: (a) the
term is contained anywhere in title, author, or ISBN, case ignored; (b) title and
author must start with the term; (c) the ISBN must match in full. Also open: whether
an ISBN typed with hyphens (978-3-16-148410-0) should match the stored 13 digits.

## OQ-012: Which texts do the empty-catalog and no-match messages show?

**Element:** UC-001  
**Raised by:** /use-case-spec, 2026-10-11  
**Blocking:** No  
**Status:** Open  
**Assumed:** A1 shows "The catalog contains no books yet."; A2 shows "No books match your search."  

The requirements name no message texts. The tests of UC-001 check the texts as written
in A1 and A2, so a change later means a change of the specification and the tests.

## OQ-013: Do the tie-breakers of the catalog sort order also ignore case?

**Element:** UC-001 BR-004  
**Raised by:** /use-case-implement, 2026-10-11  
**Blocking:** No  
**Status:** Resolved  

BR-004 sorts by title ignoring upper and lower case, then "books with the same title" by author, then by ISBN. It
does not say whether titles that differ only in case count as the same title, or whether the author order ignores
case too. Readings: (a) titles that differ only in case are the same title, and the author order ignores case as
well; ISBN orders the rest; (b) only the title ignores case, the author order is case-sensitive.

**Answer:** (a) Titles that differ only in upper and lower case count as the same title; the author order ignores upper and lower case too; the ISBN orders the rest.  
**Answered by:** Simon Martinelli, 2026-10-11  
**Resolved in:** UC-001 BR-004  

## OQ-014: Which email format must the database accept for a member?

**Element:** Entity: MEMBER.email  
**Raised by:** /use-case-implement, 2026-10-11  
**Blocking:** No  
**Status:** Resolved  

The entity model gives MEMBER.email the rule "Format: Email", but not how strict the format is, so the migration
cannot write the CHECK constraint without a choice. Readings: (a) a minimal CHECK in the database: one @, no
spaces, a non-empty local part, and a dot in the domain; (b) no CHECK in the database, and the member use cases
validate the format.

**Answer:** (a) A minimal CHECK: one @, no spaces, a non-empty local part, and a dot in the domain.  
**Answered by:** Simon Martinelli, 2026-10-11  
**Resolved in:** Entity: MEMBER.email  

## OQ-015: Can the librarian record the return of a book for a member?

**Element:** UC-003  
**Raised by:** Simon Martinelli, 2026-10-13  
**Blocking:** Yes  
**Status:** Resolved  
**Assigned to:** R. Brunner  

UC-003 has the member as its only actor: the member selects a book from their active
loans. Members sometimes drop a book in the return box without recording the return.
Readings: (a) only the member returns their own loans; the loan stays active until
they do; (b) the librarian can also record the return of any active loan, from the
overview of active loans (UC-005).

**Answer:** Only the member. The return box is emptied every evening, and the members record their returns the next morning. I do not want to record returns for others.  
**Answered by:** R. Brunner, 2026-10-14  
**Resolved in:** UC-003 BR-002  

## OQ-016: Does an ISBN typed with hyphens match a book?

**Element:** UC-001 BR-001  
**Raised by:** M. Keller, 2026-10-13  
**Blocking:** No  
**Status:** Withdrawn  
**Withdrawn:** Duplicate of OQ-011.  

Members copy the ISBN from a publisher's website, where it is written with hyphens (978-3-16-148410-0). The catalog
stores the 13 digits without hyphens.

## OQ-017: Can a signed-in member without a member record borrow a book?

**Element:** UC-002  
**Raised by:** /use-case-implement, 2026-10-19  
**Blocking:** No  
**Status:** Resolved  

A signed-in user with the role MEMBER can have no member record (the seeded account
alice of the starter). Readings: (a) not a flow: every member account has its member
record, and the service rejects the call as an error; (b) a new alternative flow with
a message.

**Answer:** (a) Not a flow of UC-002. Every member account is created together with its member record (UC-007). The service rejects the call as an error.  
**Answered by:** Simon Martinelli, 2026-10-19  
**Resolved in:** UC-002  
