package ai.unified.process.demo.book.library.loan.domain;

import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Records;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static ai.unified.process.demo.book.library.db.Tables.BOOK;
import static ai.unified.process.demo.book.library.db.Tables.LOAN;
import static ai.unified.process.demo.book.library.db.Tables.MEMBER;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.selectCount;

@Repository
public class LoanRepository {

	private final DSLContext ctx;

	public LoanRepository(DSLContext ctx) {
		this.ctx = ctx;
	}

	public Optional<Long> findMemberIdForUpdate(long appUserId) {
		return ctx.select(MEMBER.ID)
			.from(MEMBER)
			.where(MEMBER.USER_ID.eq(appUserId))
			.forUpdate()
			.fetchOptional(MEMBER.ID);
	}

	public Optional<Long> findMemberId(long appUserId) {
		return ctx.select(MEMBER.ID).from(MEMBER).where(MEMBER.USER_ID.eq(appUserId)).fetchOptional(MEMBER.ID);
	}

	public Optional<BookAvailability> findAvailabilityForUpdate(long bookId) {
		return ctx.select(BOOK.ID, BOOK.TITLE, BOOK.COPIES.minus(activeLoansOf(BOOK.ID)))
			.from(BOOK)
			.where(BOOK.ID.eq(bookId))
			.forUpdate()
			.of(BOOK)
			.fetchOptional(Records.mapping(BookAvailability::new));
	}

	// UC-002 BR-002: A member has at most one active loan of the same book.
	public boolean existsActiveLoan(long memberId, long bookId) {
		return ctx.fetchExists(LOAN,
				LOAN.MEMBER_ID.eq(memberId).and(LOAN.BOOK_ID.eq(bookId)).and(LOAN.RETURNED_AT.isNull()));
	}

	// UC-002 BR-003: A member has at most five active loans at the same time.
	public int countActiveLoans(long memberId) {
		return ctx.fetchCount(LOAN, LOAN.MEMBER_ID.eq(memberId).and(LOAN.RETURNED_AT.isNull()));
	}

	public long insert(long memberId, long bookId, LocalDateTime borrowedAt) {
		return ctx.insertInto(LOAN)
			.set(LOAN.MEMBER_ID, memberId)
			.set(LOAN.BOOK_ID, bookId)
			.set(LOAN.BORROWED_AT, borrowedAt)
			.returning(LOAN.ID)
			.fetchSingle(LOAN.ID);
	}

	public List<ActiveLoan> findActiveLoans(long memberId) {
		return ctx.select(LOAN.ID, BOOK.TITLE, BOOK.AUTHOR, LOAN.BORROWED_AT)
			.from(LOAN)
			.join(BOOK)
			.on(BOOK.ID.eq(LOAN.BOOK_ID))
			// UC-003 BR-002: A member sees and returns only their own active loans.
			.where(LOAN.MEMBER_ID.eq(memberId))
			.and(LOAN.RETURNED_AT.isNull())
			.orderBy(LOAN.BORROWED_AT, LOAN.ID)
			.fetch(Records.mapping(ActiveLoan::new));
	}

	public Optional<LoanToReturn> findActiveLoanForUpdate(long loanId) {
		return ctx.select(LOAN.ID, LOAN.MEMBER_ID, BOOK.TITLE)
			.from(LOAN)
			.join(BOOK)
			.on(BOOK.ID.eq(LOAN.BOOK_ID))
			.where(LOAN.ID.eq(loanId))
			.and(LOAN.RETURNED_AT.isNull())
			.forUpdate()
			.of(LOAN)
			.fetchOptional(Records.mapping(LoanToReturn::new));
	}

	public void markReturned(long loanId, LocalDateTime returnedAt) {
		ctx.update(LOAN).set(LOAN.RETURNED_AT, returnedAt).where(LOAN.ID.eq(loanId)).execute();
	}

	private Field<Integer> activeLoansOf(Field<Long> bookId) {
		return field(selectCount().from(LOAN).where(LOAN.BOOK_ID.eq(bookId)).and(LOAN.RETURNED_AT.isNull()));
	}

}
