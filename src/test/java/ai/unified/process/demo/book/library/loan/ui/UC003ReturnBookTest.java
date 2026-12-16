package ai.unified.process.demo.book.library.loan.ui;

import ai.unified.process.demo.book.library.core.ui.AbstractBrowserlessTest;
import ai.unified.process.demo.book.library.loan.domain.ActiveLoan;
import ai.unified.process.demo.book.library.usecase.UseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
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
 * UC-003 Return Book. Drives the return view against the real LoanService and database.
 * Test data: R__uc003_return_book.sql (Dora and her loans), R__uc002_borrow_book.sql
 * (Alice without an active loan, Bob with five).
 */
class UC003ReturnBookTest extends AbstractBrowserlessTest {

	private static final long DORA = 921;

	// Dora's active loan of Specification by Example (book 921, 1 copy)
	private static final long SPECIFICATION_BY_EXAMPLE_LOAN = 921;

	private static final long SPECIFICATION_BY_EXAMPLE = 921;

	@Autowired
	private JdbcClient jdbcClient;

	@AfterEach
	void restoreTheReturnedLoan() {
		// The return of the test changes the seeded loan 921: make it active again, and
		// remove the loans the BR-001 test borrows (ids from the sequence, 1000 and up)
		jdbcClient.sql("delete from loan where member_id = ? and id >= 1000").param(DORA).update();
		jdbcClient.sql("update loan set returned_at = null where id = ?").param(SPECIFICATION_BY_EXAMPLE_LOAN).update();
	}

	@Test
	@WithUserDetails("dora")
	@UseCase(id = "UC-003", businessRules = { "BR-002" })
	void return_view_lists_the_active_loans_of_the_member_with_title_author_and_borrowing() {
		navigate(ReturnBookView.class);

		// Step 2: Dora's two active loans, not her returned one and not the loans of
		// other
		// members (BR-002)
		Grid<ActiveLoan> grid = loanGrid();
		assertThat(column(grid, 0)).containsExactly("Specification by Example", "User Story Mapping");
		assertThat(column(grid, 1)).containsExactly("Gojko Adzic", "Jeff Patton");
		assertThat(column(grid, 2)).containsExactly("2026-09-10 11:00", "2026-09-12 17:45");
	}

	@Test
	@WithUserDetails("dora")
	@UseCase(id = "UC-003", businessRules = { "BR-002" }, requirements = { "NFR-007" })
	void member_returns_a_book() {
		var before = LocalDateTime.now();
		navigate(ReturnBookView.class);

		returnBook("Specification by Example");

		// Step 5: the message and the active loans without the returned book
		assertThat(test(find(Notification.class).single()).getText())
			.isEqualTo("You returned Specification by Example.");
		assertThat(column(loanGrid(), 0)).containsExactly("User Story Mapping");
		// Success postcondition and NFR-007: the loan stays as history with the date and
		// time of the borrowing and of the return
		assertThat(jdbcClient.sql("select borrowed_at, returned_at from loan where id = ?")
			.param(SPECIFICATION_BY_EXAMPLE_LOAN)
			.query((rs, rowNum) -> new RecordedLoan(rs.getObject("borrowed_at", LocalDateTime.class),
					rs.getObject("returned_at", LocalDateTime.class)))
			.single()).satisfies(loan -> {
				assertThat(loan.borrowedAt()).isEqualTo(LocalDateTime.of(2026, 9, 10, 11, 0));
				assertThat(loan.returnedAt()).isBetween(before, LocalDateTime.now());
			});
		// Success postcondition: the available copies are one higher (1 copy, 0 -> 1)
		assertThat(availableCopies(SPECIFICATION_BY_EXAMPLE)).isEqualTo(1);
	}

	@Test
	@WithUserDetails("dora")
	@UseCase(id = "UC-003", businessRules = { "BR-001" })
	void after_the_return_the_member_can_borrow_the_book_again() {
		navigate(ReturnBookView.class);
		returnBook("Specification by Example");

		// UC-002 starts in the catalog; by route, because a view does not use the views
		// of
		// another feature
		UI.getCurrent().navigate("catalog");
		borrowFromCatalog("Specification by Example");

		assertThat(find(Notification.class).all().stream().map(n -> test(n).getText()).toList())
			.contains("You borrowed Specification by Example.");
		assertThat(
				jdbcClient.sql("select count(*) from loan where member_id = ? and book_id = ? and returned_at is null")
					.param(DORA)
					.param(SPECIFICATION_BY_EXAMPLE)
					.query(Long.class)
					.single())
			.isEqualTo(1);
	}

	@Test
	@WithUserDetails("alice")
	@UseCase(id = "UC-003", scenario = "A1: No active loan")
	void member_without_an_active_loan_sees_the_message() {
		navigate(ReturnBookView.class);

		Grid<ActiveLoan> grid = loanGrid();
		assertThat(test(grid).size()).isZero();
		assertThat(grid.getEmptyStateText()).isEqualTo("You have no books at home.");
	}

	private void returnBook(String title) {
		Grid<ActiveLoan> grid = loanGrid();
		int row = column(grid, 0).indexOf(title);
		grid.select(test(grid).getRow(row));
		test(find(Button.class).withText("Return").single()).click();
	}

	private void borrowFromCatalog(String title) {
		Grid<Object> grid = find(Grid.class).id("catalog-grid");
		int row = IntStream.range(0, test(grid).size())
			.filter(index -> test(grid).getCellText(index, 0).equals(title))
			.findFirst()
			.orElseThrow();
		grid.select(test(grid).getRow(row));
		test(find(Button.class).withText("Borrow").single()).click();
	}

	private Grid<ActiveLoan> loanGrid() {
		return find(Grid.class).id("loan-grid");
	}

	private List<String> column(Grid<?> grid, int column) {
		return IntStream.range(0, test(grid).size()).mapToObj(row -> test(grid).getCellText(row, column)).toList();
	}

	private int availableCopies(long bookId) {
		return jdbcClient.sql("""
				select b.copies - (select count(*) from loan l where l.book_id = b.id and l.returned_at is null)
				from book b where b.id = ?""").param(bookId).query(Integer.class).single();
	}

	private record RecordedLoan(LocalDateTime borrowedAt, LocalDateTime returnedAt) {
	}

}
