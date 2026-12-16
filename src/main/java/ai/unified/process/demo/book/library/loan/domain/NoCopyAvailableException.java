package ai.unified.process.demo.book.library.loan.domain;

public class NoCopyAvailableException extends BusinessRuleException {

	public NoCopyAvailableException(String title) {
		super("All copies of " + title + " are on loan.");
	}

}
