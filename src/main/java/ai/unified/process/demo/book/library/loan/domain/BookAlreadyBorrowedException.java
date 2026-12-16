package ai.unified.process.demo.book.library.loan.domain;

public class BookAlreadyBorrowedException extends BusinessRuleException {

	public BookAlreadyBorrowedException(String title) {
		super("You already have " + title + " at home.");
	}

}
