package ai.unified.process.demo.book.library.loan.domain;

public class BookNotFoundException extends NotFoundException {

	public BookNotFoundException(long bookId) {
		super("No book with the id " + bookId);
	}

}
