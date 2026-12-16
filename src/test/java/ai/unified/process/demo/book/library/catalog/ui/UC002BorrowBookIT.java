package ai.unified.process.demo.book.library.catalog.ui;

import ai.unified.process.demo.book.library.TestcontainersConfiguration;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;
import org.vaadin.addons.dramafinder.element.ButtonElement;
import org.vaadin.addons.dramafinder.element.GridElement;
import org.vaadin.addons.dramafinder.element.NotificationElement;
import org.vaadin.addons.dramafinder.element.PasswordFieldElement;
import org.vaadin.addons.dramafinder.element.TextFieldElement;

/**
 * End-to-end test for UC-002 "Borrow Book" in a real browser against the running
 * application. Test data: R__uc001_search_catalog.sql (the books),
 * R__uc002_borrow_book.sql (alice without a loan, bob with five, carla with The Mythical
 * Man-Month). Passwords equal the user names.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@DisplayName("UC-002: Borrow Book")
class UC002BorrowBookIT extends AbstractBasePlaywrightIT {

	private static final int ISBN = 2;

	@LocalServerPort
	private int port;

	@Autowired
	private JdbcClient jdbcClient;

	@Override
	public String getUrl() {
		return String.format("http://localhost:%d/", port);
	}

	@Override
	public String getView() {
		return "catalog";
	}

	@AfterEach
	void removeCreatedLoan() {
		// The UI offers no way to remove a loan (a return keeps it as history): delete
		// exactly
		// the loan the main success scenario creates, Alice Keller's (member 911) of The
		// Pragmatic Programmer by David Thomas (book 902)
		jdbcClient.sql("delete from loan where member_id = 911 and book_id = 902").update();
	}

	@Nested
	@DisplayName("Main Success Scenario")
	class MainSuccessScenario {

		@BeforeEach
		void login() {
			signIn("alice");
		}

		@Test
		@DisplayName("Step 6: The message and the new available copies are shown")
		void member_borrows_a_book() {
			GridElement grid = GridElement.getById(page, "catalog-grid");
			grid.waitForGridToStopLoading();
			// The Pragmatic Programmer by David Thomas: 2 copies, no loan
			int row = grid.findRowIndexesWithColumnText(ISBN, "9780135957059").get(0);
			grid.select(row);
			ButtonElement.getByText(page, "Borrow").click();

			PlaywrightAssertions.assertThat(new NotificationElement(page).getContentLocator())
				.hasText("You borrowed The Pragmatic Programmer.");
			PlaywrightAssertions.assertThat(grid.findCell(row, "Available Copies").get().getCellContentLocator())
				.hasText("1");
		}

	}

	@Nested
	@DisplayName("A1: No Copy Available")
	class A1NoCopyAvailable {

		@BeforeEach
		void login() {
			signIn("alice");
		}

		@Test
		@DisplayName("A1: Borrowing a book without an available copy shows the message")
		void book_without_an_available_copy() {
			// Domain-Driven Design: 2 copies, 2 active loans
			borrow("9780321125217");

			assertErrorMessage("All copies of Domain-Driven Design are on loan.");
		}

	}

	@Nested
	@DisplayName("A2: Book Already Borrowed")
	class A2BookAlreadyBorrowed {

		@BeforeEach
		void login() {
			signIn("carla");
		}

		@Test
		@DisplayName("A2: Borrowing a book the member already has shows the message")
		void book_already_borrowed() {
			// The Mythical Man-Month: carla has one of its two copies
			borrow("9780201835953");

			assertErrorMessage("You already have The Mythical Man-Month at home.");
		}

	}

	@Nested
	@DisplayName("A3: Loan Limit Reached")
	class A3LoanLimitReached {

		@BeforeEach
		void login() {
			signIn("bob");
		}

		@Test
		@DisplayName("A3: A member with five active loans cannot borrow a sixth book")
		void loan_limit_reached() {
			// The Pragmatic Programmer by David Thomas: available, but bob has five loans
			borrow("9780135957059");

			assertErrorMessage("You have five books at home. Return one before you borrow another.");
		}

	}

	private void signIn(String username) {
		TextFieldElement.getByLabel(page, "Username").setValue(username);
		PasswordFieldElement.getByLabel(page, "Password").setValue(username);
		ButtonElement.getByText(page, "Log in").click();
		page.waitForURL(url -> !url.contains("/login"));
		page.navigate(getUrl() + getView());
	}

	private void borrow(String isbn) {
		GridElement grid = GridElement.getById(page, "catalog-grid");
		grid.waitForGridToStopLoading();
		grid.select(grid.findRowIndexesWithColumnText(ISBN, isbn).get(0));
		ButtonElement.getByText(page, "Borrow").click();
	}

	private void assertErrorMessage(String message) {
		// The error notification holds its OK button next to the message, so its content
		// contains the full message
		PlaywrightAssertions.assertThat(new NotificationElement(page).getContentLocator()).containsText(message);
	}

}
