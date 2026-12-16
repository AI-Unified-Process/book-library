package ai.unified.process.demo.book.library.catalog.domain;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Records;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.util.List;

import static ai.unified.process.demo.book.library.db.Tables.BOOK;
import static ai.unified.process.demo.book.library.db.Tables.LOAN;

@Repository
public class BookRepository {

	private final DSLContext ctx;

	public BookRepository(DSLContext ctx) {
		this.ctx = ctx;
	}

	public List<BookListItem> findAll(BookFilter filter, int offset, int limit) {
		return ctx.select(BOOK.ID, BOOK.TITLE, BOOK.AUTHOR, BOOK.ISBN, availableCopies())
			.from(BOOK)
			.where(conditions(filter))
			// UC-001 BR-004: Sorted by title, then author (case ignored), then ISBN.
			.orderBy(DSL.lower(BOOK.TITLE), DSL.lower(BOOK.AUTHOR), BOOK.ISBN)
			.offset(offset)
			.limit(limit)
			.fetch(Records.mapping(BookListItem::new));
	}

	public int count(BookFilter filter) {
		return ctx.fetchCount(BOOK, conditions(filter));
	}

	private static Field<Integer> availableCopies() {
		// UC-001 BR-003: Available copies are the copies minus the active loans.
		Field<Integer> activeLoans = DSL
			.field(DSL.selectCount().from(LOAN).where(LOAN.BOOK_ID.eq(BOOK.ID)).and(LOAN.RETURNED_AT.isNull()));
		return BOOK.COPIES.minus(activeLoans).as("available_copies");
	}

	private static Condition conditions(BookFilter filter) {
		String searchTerm = filter.searchTerm() == null ? "" : filter.searchTerm().strip();
		// UC-001 BR-002: An empty or blank search term lists all books.
		if (searchTerm.isEmpty()) {
			return DSL.noCondition();
		}
		// UC-001 BR-001: Title, author, or ISBN contains the trimmed term, case ignored.
		return BOOK.TITLE.containsIgnoreCase(searchTerm)
			.or(BOOK.AUTHOR.containsIgnoreCase(searchTerm))
			.or(BOOK.ISBN.containsIgnoreCase(searchTerm));
	}

}
