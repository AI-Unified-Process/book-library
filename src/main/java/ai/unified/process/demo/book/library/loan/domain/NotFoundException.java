package ai.unified.process.demo.book.library.loan.domain;

/**
 * The entity the actor refers to does not exist.
 */
public abstract class NotFoundException extends RuntimeException {

	protected NotFoundException(String message) {
		super(message);
	}

}
