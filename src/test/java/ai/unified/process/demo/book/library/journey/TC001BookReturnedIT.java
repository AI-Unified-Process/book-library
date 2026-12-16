package ai.unified.process.demo.book.library.journey;

import ai.unified.process.demo.book.library.TestcontainersConfiguration;
import ai.unified.process.demo.book.library.usecase.TestCase;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Executes test case TC-001 (docs/test_cases/TC-001-book-returned.md): alice finds a book
 * (UC-001), borrows a copy (UC-002), and returns it (UC-003).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestCase(id = "TC-001", useCases = { "UC-001", "UC-002", "UC-003" })
class TC001BookReturnedIT extends AbstractBasePlaywrightIT {

	private static final String BOOK = "The Pragmatic Programmer";

	// The edition by David Thomas: 2 copies, none on loan (R__uc001_search_catalog.sql)
	private static final String AUTHOR = "David Thomas";

	private static final int TITLE = 0;

	private static final int AUTHOR_COLUMN = 1;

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
	@DisplayName("TC-001: Book Returned")
	void book_returned() {
		// Step 1: Search book
		searchCatalog("Pragmatic");
		// Step 2: Verify copies
		assertAvailableCopies(BOOK, AUTHOR, "2");
		// Step 3: Borrow book
		borrowBook(BOOK, AUTHOR);
		// Step 4: Verify loan
		assertNotification("You borrowed The Pragmatic Programmer.");
		assertAvailableCopies(BOOK, AUTHOR, "1");
		// Step 5: Return book
		returnBook(BOOK);
		// Step 6: Verify return
		assertNotification("You returned The Pragmatic Programmer.");

		// Validation 1: Available copies
		openCatalog();
		searchCatalog("Pragmatic");
		assertAvailableCopies(BOOK, AUTHOR, "2");
		// Validation 2: Active loans
		openReturnBook();
		assertNotInActiveLoans(BOOK);
	}

	@AfterEach
	void removeTheLoanOfTheJourney() {
		// Postconditions: one returned loan of Alice Keller (member 911) for the book by
		// David Thomas (book 902). The UI offers no way to remove a loan; the seeded
		// member and book stay untouched.
		jdbcClient.sql("delete from loan where member_id = 911 and book_id = 902").update();
	}

	private void openCatalog() {
		page.navigate(getUrl() + "catalog");
		catalogGrid();
	}

	private void openReturnBook() {
		page.navigate(getUrl() + "return-book");
	}

	private void searchCatalog(String term) {
		GridElement grid = catalogGrid();
		TextFieldElement.getByLabel(page, "Search").setValue(term);
		// The first row of the filtered result contains the term in its title
		PlaywrightAssertions.assertThat(grid.findCell(0, "Title").orElseThrow().getCellContentLocator())
			.containsText(term, new LocatorAssertions.ContainsTextOptions().setIgnoreCase(true));
		grid.waitForGridToStopLoading();
	}

	private void assertAvailableCopies(String title, String author, String expected) {
		GridElement grid = catalogGrid();
		int row = rowOf(grid, title, author);
		PlaywrightAssertions.assertThat(grid.findCell(row, "Available Copies").orElseThrow().getCellContentLocator())
			.hasText(expected);
	}

	private void borrowBook(String title, String author) {
		GridElement grid = catalogGrid();
		grid.select(rowOf(grid, title, author));
		ButtonElement.getByText(page, "Borrow").click();
	}

	private void returnBook(String title) {
		openReturnBook();
		GridElement grid = loanGrid();
		grid.select(grid.findRowIndexesWithColumnText(TITLE, title).get(0));
		ButtonElement.getByText(page, "Return").click();
	}

	private void assertNotification(String message) {
		PlaywrightAssertions.assertThat(new NotificationElement(page).getContentLocator()).hasText(message);
	}

	private void assertNotInActiveLoans(String title) {
		GridElement grid = loanGrid();
		assertThat(grid.findRowIndexesWithColumnText(TITLE, title)).isEmpty();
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

	private GridElement loanGrid() {
		GridElement grid = GridElement.getById(page, "loan-grid");
		grid.waitForGridToStopLoading();
		return grid;
	}

}
