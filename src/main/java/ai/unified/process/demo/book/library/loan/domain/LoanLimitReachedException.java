package ai.unified.process.demo.book.library.loan.domain;

public class LoanLimitReachedException extends BusinessRuleException {

	public LoanLimitReachedException(int limit) {
		// The message of A3 as the specification states it, with the limit in words
		super("You have five books at home. Return one before you borrow another.");
	}

}
