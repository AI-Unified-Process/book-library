package ai.unified.process.demo.book.library.loan.domain;

import ai.unified.process.demo.book.library.core.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class LoanService {

	private static final int MAX_ACTIVE_LOANS = 5;

	private final LoanRepository loanRepository;

	private final CurrentUser currentUser;

	private final Clock clock;

	public LoanService(LoanRepository loanRepository, CurrentUser currentUser, Clock clock) {
		this.loanRepository = loanRepository;
		this.currentUser = currentUser;
		this.clock = clock;
	}

	/**
	 * UC-002 steps 2 to 5: the signed-in member borrows a copy of the book. A1, A2, and
	 * A3 when a business rule rejects it.
	 */
	@Transactional
	public BorrowedBook borrow(long bookId) {
		long memberId = loanRepository.findMemberIdForUpdate(currentUser.requireAppUserId())
			.orElseThrow(() -> new IllegalStateException("No member record for the signed-in user"));
		BookAvailability book = loanRepository.findAvailabilityForUpdate(bookId)
			.orElseThrow(() -> new BookNotFoundException(bookId));

		// UC-002 BR-001: A book can be borrowed only while copies are available.
		if (book.availableCopies() <= 0) {
			throw new NoCopyAvailableException(book.title());
		}
		// UC-002 BR-002: A member has at most one active loan of the same book.
		if (loanRepository.existsActiveLoan(memberId, bookId)) {
			throw new BookAlreadyBorrowedException(book.title());
		}
		// UC-002 BR-003: A member has at most five active loans at the same time.
		if (loanRepository.countActiveLoans(memberId) >= MAX_ACTIVE_LOANS) {
			throw new LoanLimitReachedException(MAX_ACTIVE_LOANS);
		}
		loanRepository.insert(memberId, bookId, LocalDateTime.now(clock));
		return new BorrowedBook(book.id(), book.title(), book.availableCopies() - 1);
	}

	/**
	 * UC-003 step 2, A1: the active loans of the signed-in member, oldest first; an empty
	 * list leads to A1.
	 */
	public List<ActiveLoan> activeLoans() {
		return loanRepository.findActiveLoans(requireMemberId());
	}

	/**
	 * UC-003 steps 3 and 4: the signed-in member returns one of their active loans; the
	 * current date and time is recorded as the return.
	 */
	@Transactional
	public ReturnedBook returnBook(long loanId) {
		long memberId = requireMemberId();
		LoanToReturn loan = loanRepository.findActiveLoanForUpdate(loanId)
			.orElseThrow(() -> new LoanNotFoundException(loanId));
		// UC-003 BR-002: A member returns only their own active loans.
		if (loan.memberId() != memberId) {
			throw new LoanNotFoundException(loanId);
		}
		loanRepository.markReturned(loan.id(), LocalDateTime.now(clock));
		return new ReturnedBook(loan.id(), loan.title());
	}

	private long requireMemberId() {
		return loanRepository.findMemberId(currentUser.requireAppUserId())
			.orElseThrow(() -> new IllegalStateException("No member record for the signed-in user"));
	}

}
