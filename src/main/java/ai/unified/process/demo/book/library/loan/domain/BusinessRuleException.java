package ai.unified.process.demo.book.library.loan.domain;

import java.util.Objects;

/**
 * A business rule rejects the request: it is well-formed but not allowed. The message is
 * the one the specification states for the alternative flow, so it is never null.
 */
public abstract class BusinessRuleException extends RuntimeException {

	protected BusinessRuleException(String message) {
		super(message);
	}

	@Override
	public String getMessage() {
		return Objects.requireNonNull(super.getMessage());
	}

}
