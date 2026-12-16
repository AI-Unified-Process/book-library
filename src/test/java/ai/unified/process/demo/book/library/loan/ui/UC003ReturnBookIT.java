package ai.unified.process.demo.book.library.loan.ui;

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

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end test for UC-003 "Return Book" in a real browser against the running
 * application. Test data: R__uc003_return_book.sql (dora with two active loans),
 * R__uc002_borrow_book.sql (alice without an active loan). Passwords equal the user
 * names.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@DisplayName("UC-003: Return Book")
class UC003ReturnBookIT extends AbstractBasePlaywrightIT {

	private static final int TITLE = 0;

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
		return "return-book";
	}

	@AfterEach
	void restoreTheReturnedLoan() {
		// The UI cannot undo a return: make Dora's seeded loan of User Story Mapping
		// (loan 922)
		// active again, the one row the main success scenario changes
		jdbcClient.sql("update loan set returned_at = null where id = 922").update();
	}

	@Nested
	@DisplayName("Main Success Scenario")
	class MainSuccessScenario {

		@BeforeEach
		void login() {
			signIn("dora");
		}

		@Test
		@DisplayName("Step 5: The message and the active loans without the returned book are shown")
		void member_returns_a_book() {
			GridElement grid = loanGrid();
			// Step 2: Dora's two active loans, oldest first
			grid.assertRowCount(2);
			grid.waitForGridToStopLoading();
			grid.assertCellContent(0, "Title", "Specification by Example");
			grid.assertCellContent(1, "Title", "User Story Mapping");

			grid.select(grid.findRowIndexesWithColumnText(TITLE, "User Story Mapping").get(0));
			ButtonElement.getByText(page, "Return").click();

			PlaywrightAssertions.assertThat(new NotificationElement(page).getContentLocator())
				.hasText("You returned User Story Mapping.");
			grid.assertRowCount(1);
			grid.assertCellContent(0, "Title", "Specification by Example");
		}

	}

	@Nested
	@DisplayName("A1: No active loan")
	class A1NoActiveLoan {

		@BeforeEach
		void login() {
			signIn("alice");
		}

		@Test
		@DisplayName("A1: A member without an active loan sees the message")
		void member_without_an_active_loan() {
			GridElement grid = loanGrid();

			// The grid holds its header cells next to the message, so its text contains
			// the full message
			PlaywrightAssertions.assertThat(grid.getLocator()).containsText("You have no books at home.");
			assertThat(grid.getTotalRowCount()).isZero();
		}

	}

	private void signIn(String username) {
		TextFieldElement.getByLabel(page, "Username").setValue(username);
		PasswordFieldElement.getByLabel(page, "Password").setValue(username);
		ButtonElement.getByText(page, "Log in").click();
		page.waitForURL(url -> !url.contains("/login"));
		page.navigate(getUrl() + getView());
	}

	private GridElement loanGrid() {
		GridElement grid = GridElement.getById(page, "loan-grid");
		grid.waitForGridToStopLoading();
		return grid;
	}

}
