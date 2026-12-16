package ai.unified.process.demo.book.library.catalog.ui;

import ai.unified.process.demo.book.library.TestcontainersConfiguration;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;
import org.vaadin.addons.dramafinder.element.ButtonElement;
import org.vaadin.addons.dramafinder.element.GridElement;
import org.vaadin.addons.dramafinder.element.PasswordFieldElement;
import org.vaadin.addons.dramafinder.element.TextFieldElement;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end test for UC-001 "Search Catalog" in a real browser against the running
 * application. Every expected value comes from the specification or the test data in
 * src/test/resources/db/migration/R__uc001_search_catalog.sql, never from a run of the
 * code.
 * <p>
 * A1 Catalog Is Empty is tested in the integration layer (UC001SearchCatalogTest); the
 * running application has one data set, and the test data fills the catalog.
 */
@Import(TestcontainersConfiguration.class) // the database the project's other Spring
											// tests use
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@DisplayName("UC-001: Search Catalog")
class UC001SearchCatalogIT extends AbstractBasePlaywrightIT {

	private static final int ISBN = 2;

	// The books of R__uc001_search_catalog.sql in the order of BR-004. The database also
	// holds
	// the books of the other use cases' test data, so they are a subsequence of the
	// catalog.
	private static final List<String> CATALOG_ISBNS = List.of("9780132350884", "9780321125217", "9780321278654",
			"9780134757599", "9780201485677", "9780201616224", "9780135957059", "9780131177055");

	@LocalServerPort
	private int port;

	@Override
	public String getUrl() {
		return String.format("http://localhost:%d/", port);
	}

	@Override
	public String getView() {
		return "catalog";
	}

	@BeforeEach
	void login() {
		// Precondition: the actor is signed in - as the seeded demo member the login view
		// names
		TextFieldElement.getByLabel(page, "Username").setValue("alice");
		PasswordFieldElement.getByLabel(page, "Password").setValue("alice");
		ButtonElement.getByText(page, "Log in").click();
		page.waitForURL(url -> !url.contains("/login"));
		page.navigate(getUrl() + getView());
	}

	@Test
	@DisplayName("NFR-003: A request without a signed-in user is redirected to the sign-in screen")
	void catalog_requires_a_signed_in_user() {
		// A request without the session cookie of the signed-in user
		page.context().clearCookies();
		page.navigate(getUrl() + getView());

		page.waitForURL(url -> url.endsWith("/login"));
		TextFieldElement.getByLabel(page, "Username").assertVisible();
	}

	@Nested
	@DisplayName("Main Success Scenario")
	class MainSuccessScenario {

		@Test
		@DisplayName("Step 2: The catalog shows the columns Title, Author, ISBN, and Available Copies")
		void catalog_shows_the_columns() {
			GridElement grid = catalogGrid();

			assertThat(grid.getHeaderCellContents()).containsExactly("Title", "Author", "ISBN", "Available Copies");
			// Clean Code: first in the order of BR-004, 3 copies, 1 active loan
			grid.assertCellContent(0, "Title", "Clean Code");
			grid.assertCellContent(0, "Author", "Robert C. Martin");
			grid.assertCellContent(0, "ISBN", "9780132350884");
			grid.assertCellContent(0, "Available Copies", "2");
		}

		@Test
		@DisplayName("Step 2: All books are sorted by title, then author, then ISBN")
		void catalog_is_sorted() {
			GridElement grid = catalogGrid();

			assertThat(grid.getColumnTexts(ISBN)).containsSubsequence(CATALOG_ISBNS);
		}

		@Test
		@DisplayName("Step 4: A search term shows the matching books")
		void search_shows_the_matching_books() {
			GridElement grid = catalogGrid();

			TextFieldElement.getByLabel(page, "Search").setValue("fowler");

			// Row 0 of the filtered result differs from row 0 of the full catalog
			grid.assertCellContent(0, "ISBN", "9780134757599");
			grid.assertCellContent(1, "ISBN", "9780201485677");
			assertThat(grid.getTotalRowCount()).isEqualTo(2);
		}

	}

	@Nested
	@DisplayName("A2: No Book Matches")
	class A2NoBookMatches {

		@Test
		@DisplayName("A2: A search term without a match shows the message instead of the list")
		void search_without_a_match_shows_the_message() {
			GridElement grid = catalogGrid();

			TextFieldElement.getByLabel(page, "Search").setValue("Harry Potter");

			// The grid holds its header cells next to the message, so its text contains
			// the full message
			PlaywrightAssertions.assertThat(grid.getLocator()).containsText("No books match your search.");
			assertThat(grid.getTotalRowCount()).isZero();
		}

	}

	@Nested
	@DisplayName("A3: Search Term Cleared")
	class A3SearchTermCleared {

		@Test
		@DisplayName("A3: Clearing the search term lists all books again")
		void clearing_the_search_term_lists_all_books() {
			GridElement grid = catalogGrid();
			TextFieldElement search = TextFieldElement.getByLabel(page, "Search");
			search.setValue("fowler");
			grid.assertCellContent(0, "ISBN", "9780134757599");

			search.clickClearButton();

			// Clean Code is first in the whole catalog, Refactoring in the filtered
			// result
			grid.assertCellContent(0, "ISBN", "9780132350884");
			grid.waitForGridToStopLoading();
			assertThat(grid.getColumnTexts(ISBN)).containsSubsequence(CATALOG_ISBNS);
		}

	}

	private GridElement catalogGrid() {
		GridElement grid = GridElement.getById(page, "catalog-grid");
		// The lazy grid is attached before its first rows arrive: wait for both
		page.waitForFunction("g => g._flatSize > 0", grid.getLocator().elementHandle());
		grid.waitForGridToStopLoading();
		return grid;
	}

}
