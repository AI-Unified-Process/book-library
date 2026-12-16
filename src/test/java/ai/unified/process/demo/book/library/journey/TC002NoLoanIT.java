package ai.unified.process.demo.book.library.journey;

import ai.unified.process.demo.book.library.TestcontainersConfiguration;
import ai.unified.process.demo.book.library.usecase.TestCase;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;
import org.vaadin.addons.dramafinder.element.ButtonElement;
import org.vaadin.addons.dramafinder.element.GridElement;
import org.vaadin.addons.dramafinder.element.NotificationElement;
import org.vaadin.addons.dramafinder.element.PasswordFieldElement;
import org.vaadin.addons.dramafinder.element.TextFieldElement;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Executes test case TC-002 (docs/test_cases/TC-002-no-loan.md): alice finds a book whose
 * copies are all on loan (UC-001) and tries to borrow it (UC-002). The journey records no
 * loan, so it needs no cleanup.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestCase(id = "TC-002", useCases = { "UC-001", "UC-002" })
class TC002NoLoanIT extends AbstractBasePlaywrightIT {

	private static final String BOOK = "Domain-Driven Design";

	// 2 copies, both on loan to other members (R__uc001_search_catalog.sql)
	private static final String AUTHOR = "Eric Evans";

	private static final int TITLE = 0;

	private static final int AUTHOR_COLUMN = 1;

	@LocalServerPort
	private int port;

	@Override
	public String getUrl() {
		return String.format("http://localhost:%d/", port);
	}

	@Override
	public String getView() {
		// Route of the first Flow step
		return "catalog";
	}

	@BeforeEach
	void login() {
		// Precondition: the member is signed in as alice (password equals the user name)
		TextFieldElement.getByLabel(page, "Username").setValue("alice");
		PasswordFieldElement.getByLabel(page, "Password").setValue("alice");
		ButtonElement.getByText(page, "Log in").click();
		page.waitForURL(url -> !url.contains("/login"));
		openCatalog();
	}

	@Test
	@DisplayName("TC-002: No Loan")
	void no_loan() {
		// Step 1: Search book
		searchCatalog("Domain-Driven");
		// Step 2: Borrow book
		borrowBook(BOOK, AUTHOR);
		// Step 3: Verify no loan
		// The error notification holds its OK button next to the message, so its content
		// contains the full message
		PlaywrightAssertions.assertThat(new NotificationElement(page).getContentLocator())
			.containsText("All copies of Domain-Driven Design are on loan.");

		// Validation 1: Available copies
		openCatalog();
		searchCatalog("Domain-Driven");
		assertAvailableCopies(BOOK, AUTHOR, "0");
	}

	private void openCatalog() {
		page.navigate(getUrl() + "catalog");
		catalogGrid();
	}

	private void searchCatalog(String term) {
		GridElement grid = catalogGrid();
		TextFieldElement.getByLabel(page, "Search").setValue(term);
		// The first row of the filtered result contains the term in its title
		PlaywrightAssertions.assertThat(grid.findCell(0, "Title").orElseThrow().getCellContentLocator())
			.containsText(term, new LocatorAssertions.ContainsTextOptions().setIgnoreCase(true));
		grid.waitForGridToStopLoading();
	}

	private void borrowBook(String title, String author) {
		GridElement grid = catalogGrid();
		grid.select(rowOf(grid, title, author));
		ButtonElement.getByText(page, "Borrow").click();
	}

	private void assertAvailableCopies(String title, String author, String expected) {
		GridElement grid = catalogGrid();
		int row = rowOf(grid, title, author);
		PlaywrightAssertions.assertThat(grid.findCell(row, "Available Copies").orElseThrow().getCellContentLocator())
			.hasText(expected);
	}

	private int rowOf(GridElement grid, String title, String author) {
		List<Integer> rows = grid.findRowIndexesWithColumnText(AUTHOR_COLUMN, author)
			.stream()
			.filter(row -> title.equals(grid.findCell(row, TITLE).orElseThrow().getText()))
			.toList();
		assertThat(rows).as("row of %s by %s", title, author).hasSize(1);
		return rows.get(0);
	}

	private GridElement catalogGrid() {
		GridElement grid = GridElement.getById(page, "catalog-grid");
		grid.waitForGridToStopLoading();
		return grid;
	}

}
