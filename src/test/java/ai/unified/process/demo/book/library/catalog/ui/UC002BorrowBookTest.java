package ai.unified.process.demo.book.library.catalog.ui;

import ai.unified.process.demo.book.library.catalog.domain.BookListItem;
import ai.unified.process.demo.book.library.core.ui.AbstractBrowserlessTest;
import ai.unified.process.demo.book.library.usecase.UseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.notification.Notification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.test.context.support.WithUserDetails;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UC-002 Borrow Book. Drives the catalog view against the real LoanService and database.
 * Test data: R__uc001_search_catalog.sql, R__uc002_borrow_book.sql.
 */
class UC002BorrowBookTest extends AbstractBrowserlessTest {

	private static final long ALICE = 911;

	private static final long BOB = 912;

	private static final long CARLA = 913;

	@Autowired
	private JdbcClient jdbcClient;

	@AfterEach
	void removeCreatedLoans() {
		// Only the loans the tests create: Alice has none in the test data
		jdbcClient.sql("delete from loan where member_id = ?").param(ALICE).update();
	}

	@Test
	@WithUserDetails("alice")
	@UseCase(id = "UC-002", businessRules = { "BR-001", "BR-002", "BR-003" }, requirements = { "NFR-007" })
	void member_borrows_a_book_with_an_available_copy() {
		var before = LocalDateTime.now();
		borrow("The Pragmatic Programmer", "David Thomas");

		// Step 6: the message and the new available copies (2 in the test data, minus
		// this loan)
		assertThat(notificationText()).isEqualTo("You borrowed The Pragmatic Programmer.");
		assertThat(row("The Pragmatic Programmer", "David Thomas").availableCopies()).isEqualTo(1);
		// Success postcondition and NFR-007: the loan, its member, and its time
		assertThat(jdbcClient.sql("""
				select b.title, l.borrowed_at from loan l join book b on b.id = l.book_id
				where l.member_id = ? and l.returned_at is null""")
			.param(ALICE)
			.query((rs, rowNum) -> new RecordedLoan(rs.getString("title"),
					rs.getObject("borrowed_at", LocalDateTime.class)))
			.list()).singleElement().satisfies(loan -> {
				assertThat(loan.title()).isEqualTo("The Pragmatic Programmer");
				assertThat(loan.borrowedAt()).isBetween(before, LocalDateTime.now());
			});
	}

	@Test
	@WithUserDetails("alice")
	@UseCase(id = "UC-002", scenario = "A1: No Copy Available", businessRules = { "BR-001" })
	void borrowing_a_book_without_an_available_copy_is_rejected() {
		borrow("Domain-Driven Design", "Eric Evans");

		assertThat(notificationText()).isEqualTo("All copies of Domain-Driven Design are on loan.");
		// Failure postcondition: no loan is recorded
		assertThat(activeLoanBookIds(ALICE)).isEmpty();
	}

	@Test
	@WithUserDetails("carla")
	@UseCase(id = "UC-002", scenario = "A2: Book Already Borrowed", businessRules = { "BR-002" })
	void borrowing_a_book_the_member_already_has_is_rejected() {
		borrow("The Mythical Man-Month", "Frederick P. Brooks");

		assertThat(notificationText()).isEqualTo("You already have The Mythical Man-Month at home.");
		// Failure postcondition: no loan is recorded, Carla keeps her one active loan
		assertThat(activeLoanBookIds(CARLA)).containsExactly(916L);
	}

	@Test
	@WithUserDetails("bob")
	@UseCase(id = "UC-002", scenario = "A3: Loan Limit Reached", businessRules = { "BR-003" })
	void member_with_five_active_loans_cannot_borrow_a_sixth_book() {
		borrow("The Pragmatic Programmer", "David Thomas");

		assertThat(notificationText()).isEqualTo("You have five books at home. Return one before you borrow another.");
		// Failure postcondition: no loan is recorded, Bob keeps exactly his five seeded
		// loans
		assertThat(activeLoanBookIds(BOB)).containsExactly(911L, 912L, 913L, 914L, 915L);
	}

	private void borrow(String title, String author) {
		navigate(SearchCatalogView.class);
		Grid<BookListItem> grid = find(Grid.class).id("catalog-grid");
		grid.select(row(title, author));
		test(find(Button.class).withText("Borrow").single()).click();
	}

	private BookListItem row(String title, String author) {
		Grid<BookListItem> grid = find(Grid.class).id("catalog-grid");
		return IntStream.range(0, test(grid).size())
			.mapToObj(index -> test(grid).getRow(index))
			.filter(book -> book.title().equals(title) && book.author().equals(author))
			.findFirst()
			.orElseThrow();
	}

	private String notificationText() {
		Notification notification = find(Notification.class).single();
		String text = test(notification).getText();
		// An error notification of the project's Notifier shows its message in a label
		// next
		// to its OK button, not as the notification's text
		return text != null ? text : find(NativeLabel.class, notification).single().getText();
	}

	private List<Long> activeLoanBookIds(long memberId) {
		return jdbcClient.sql("select book_id from loan where member_id = ? and returned_at is null order by book_id")
			.param(memberId)
			.query(Long.class)
			.list();
	}

	private record RecordedLoan(String title, LocalDateTime borrowedAt) {
	}

}
