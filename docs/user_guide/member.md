# Member

For members of the library: you find books in the catalog, borrow them, and return them.

## Signing in

The librarian creates your user account and tells you your username and your first
password. The library has no self-service sign-up and no password reset: if you
forgot your password, ask the librarian.

## Search the catalog
<!-- UC-001 spec=cd44a312d574 text=c712c4b2995e -->

Find a book in the catalog by its title, its author, or its ISBN, and see how many
copies of it are available to borrow now.

**Before you start:** Sign in with your user account.

1. Open the catalog. You see all books of the catalog, each with its title, author,
   ISBN, and available copies, in alphabetical order of the title.
2. Enter a search term. You see the books that match it, with the same information
   and in the same order.

**If the catalog contains no books:** You see the message "The catalog contains no
books yet."

**If no book matches your search term:** You see the message "No books match your
search." Enter another search term.

**If you clear the search term:** You see all books of the catalog again. A search
term of only spaces does the same.

**Good to know:** A book matches when its title, its author, or its ISBN contains your
search term. Upper and lower case do not matter, and spaces before and after the search
term are ignored. A book whose copies are all on loan stays in the list and shows 0
available copies.

**Result:** You see every book that matches your search term, each with its title,
author, ISBN, and number of available copies.

## Borrow a book
<!-- UC-002 spec=a0af3f0e3f54 text=a20afc656dba -->

Borrow a copy of a book you found in the catalog, to take it home. The library then
knows who has it.

**Before you start:** Sign in with your user account. The library must have registered
you as a member.

1. Select the book in the catalog and ask to borrow it.
2. You see the message "You borrowed <title>." and the new number of available copies
   of the book.

**If all copies of the book are on loan:** You see the message "All copies of <title>
are on loan." No loan is recorded.

**If you already have the book at home:** You see the message "You already have
<title> at home." You cannot borrow a second copy of the same book.

**If you have five books at home:** You see the message "You have five books at home.
Return one before you borrow another." Return a book first, then borrow the new one.

**Good to know:** You can borrow a book only while at least one copy is available. You
can have at most five books at home at the same time, and only one copy of each book.

**Result:** The loan is recorded with the date and time. The available copies of the
book are one lower than before.

## Return a book
<!-- UC-003 spec=1ed5fd5d0730 text=fb2b44c0418e -->

Return a book you borrowed when you bring it back to the library, so that the loan
ends and other members can borrow the copy again.

**Before you start:** Sign in with your user account.

1. Ask to return a book. You see your active loans, each with the title and author of
   the book and the date and time you borrowed it.
2. Select the book you brought back and ask to return it.
3. You see the message "You returned <title>." and your active loans without the
   returned book.

**If you have no books at home:** You see the message "You have no books at home."

**Good to know:** You can return only your own loans. After the return, you can borrow
the same book again, as long as you have fewer than five books at home.

**Result:** The loan is no longer active. The library keeps it in its history, with the
date and time of the borrowing and of the return. The available copies of the book are
one higher than before.
