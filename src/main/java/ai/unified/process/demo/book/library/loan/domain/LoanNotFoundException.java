package ai.unified.process.demo.book.library.loan.domain;

public class LoanNotFoundException extends NotFoundException {

	public LoanNotFoundException(long loanId) {
		super("No active loan with the id " + loanId + " of the signed-in member");
	}

}
