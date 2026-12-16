package ai.unified.process.demo.book.library.catalog.ui;

import ai.unified.process.demo.book.library.catalog.domain.BookListItem;
import ai.unified.process.demo.book.library.core.ui.AbstractBrowserlessTest;
import ai.unified.process.demo.book.library.usecase.UseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Use case test for UC-001 "Search Catalog". The view runs against the real service,
 * repository, and Testcontainers database. Every expected value comes from the
 * specification or from the test data in
 * src/test/resources/db/migration/R__uc001_search_catalog.sql, never from a run of the
 * code.
 */
@WithMockUser(roles = "MEMBER") // primary actor Member; the view allows MEMBER and
								// LIBRARIAN
class UC001SearchCatalogTest extends AbstractBrowserlessTest {

	// Columns of step 2, in this order
	private static final int TITLE = 0;

	private static final int AUTHOR = 1;

	private static final int ISBN = 2;

	private static final int AVAILABLE_COPIES = 3;

	// The whole catalog of the test data in the order of BR-004
	private static final List<String> CATALOG_ISBNS = List.of("9780132350884", "9780321125217", "9780321278654",
			"9780134757599", "9780201485677", "9780201616224", "9780135957059", "9780131177055");

	@Autowired
	private JdbcClient jdbcClient;

	@Test
	@UseCase(id = "UC-001")
	void catalog_shows_the_columns_title_author_isbn_and_available_copies() {
		navigate(SearchCatalogView.class);

		assertThat(catalogGrid().getColumns().stream().map(Grid.Column::getHeaderText).toList())
			.containsExactly("Title", "Author", "ISBN", "Available Copies");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-004" })
	void catalog_lists_all_books_sorted_by_title_then_author_then_isbn() {
		navigate(SearchCatalogView.class);

		// "eXtreme ..." sorts between "Domain-Driven ..." and "Refactoring" (case
		// ignored); the two
		// "Refactoring" books differ only by ISBN; the two "The Pragmatic Programmer"
		// books are ordered
		// by author, although their ISBNs are in the opposite order
		assertThat(isbns(catalogGrid())).containsSubsequence(CATALOG_ISBNS);
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-003", "BR-004" })
	void first_row_shows_title_author_isbn_and_available_copies() {
		navigate(SearchCatalogView.class);

		// Clean Code is first in the order of BR-004: 3 copies, 1 active loan
		Grid<BookListItem> grid = catalogGrid();
		assertThat(test(grid).getCellText(0, TITLE)).isEqualTo("Clean Code");
		assertThat(test(grid).getCellText(0, AUTHOR)).isEqualTo("Robert C. Martin");
		assertThat(test(grid).getCellText(0, ISBN)).isEqualTo("9780132350884");
		assertThat(test(grid).getCellText(0, AVAILABLE_COPIES)).isEqualTo("2");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-003" })
	void available_copies_are_the_copies_minus_the_active_loans_only() {
		navigate(SearchCatalogView.class);

		// Clean Code: 3 copies, 1 active loan, 1 returned loan that does not count
		assertThat(availableCopiesOf("9780132350884")).isEqualTo("2");
		// Refactoring (9780134757599): 4 copies, no loan
		assertThat(availableCopiesOf("9780134757599")).isEqualTo("4");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-003" })
	void book_without_an_available_copy_stays_in_the_list_and_shows_zero() {
		navigate(SearchCatalogView.class);

		// Domain-Driven Design: 2 copies, 2 active loans
		assertThat(isbns(catalogGrid())).contains("9780321125217");
		assertThat(availableCopiesOf("9780321125217")).isEqualTo("0");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-001" })
	void search_term_matches_the_title() {
		navigate(SearchCatalogView.class);

		search("code");

		// Clean Code, Working Effectively with Legacy Code
		assertThat(isbns(catalogGrid())).containsExactly("9780132350884", "9780131177055");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-001" })
	void search_term_matches_the_author_ignoring_case() {
		navigate(SearchCatalogView.class);

		search("FOWLER");

		assertThat(isbns(catalogGrid())).containsExactly("9780134757599", "9780201485677");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-001" })
	void search_term_matches_a_part_of_the_isbn() {
		navigate(SearchCatalogView.class);

		search("0321125217");

		assertThat(titles(catalogGrid())).containsExactly("Domain-Driven Design");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-001" })
	void spaces_before_and_after_the_search_term_are_ignored() {
		navigate(SearchCatalogView.class);

		search("  fowler  ");

		assertThat(isbns(catalogGrid())).containsExactly("9780134757599", "9780201485677");
	}

	@Test
	@UseCase(id = "UC-001", businessRules = { "BR-001", "BR-004" })
	void matching_books_are_listed_in_the_same_order() {
		navigate(SearchCatalogView.class);

		// "Martin" is the last name of Robert C. Martin and the first name of Martin
		// Fowler
		search("Martin");

		assertThat(isbns(catalogGrid())).containsExactly("9780132350884", "9780134757599", "9780201485677");
	}

	@Test
	@Transactional
	@UseCase(id = "UC-001", scenario = "A1: Catalog Is Empty")
	void empty_catalog_shows_the_message() {
		// Empty the catalog inside the test transaction; the rollback restores the shared
		// test data
		jdbcClient.sql("delete from loan").update();
		jdbcClient.sql("delete from book").update();

		navigate(SearchCatalogView.class);

		Grid<BookListItem> grid = catalogGrid();
		assertThat(test(grid).size()).isZero();
		assertThat(grid.getEmptyStateText()).isEqualTo("The catalog contains no books yet.");
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A2: No Book Matches")
	void search_without_a_match_shows_the_message_instead_of_the_list() {
		navigate(SearchCatalogView.class);

		search("Harry Potter");

		Grid<BookListItem> grid = catalogGrid();
		assertThat(test(grid).size()).isZero();
		assertThat(grid.getEmptyStateText()).isEqualTo("No books match your search.");
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A2: No Book Matches", businessRules = { "BR-001" })
	void after_no_match_a_new_search_term_lists_the_matching_books() {
		navigate(SearchCatalogView.class);
		search("Harry Potter");

		// A2 continues at step 3
		search("code");

		assertThat(isbns(catalogGrid())).containsExactly("9780132350884", "9780131177055");
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A3: Search Term Cleared", businessRules = { "BR-002" })
	void clearing_the_search_term_lists_all_books() {
		navigate(SearchCatalogView.class);
		search("fowler");

		test(searchField()).clear();

		assertThat(isbns(catalogGrid())).containsSubsequence(CATALOG_ISBNS);
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A3: Search Term Cleared", businessRules = { "BR-002" })
	void search_term_of_only_spaces_lists_all_books() {
		navigate(SearchCatalogView.class);
		search("fowler");

		search("   ");

		assertThat(isbns(catalogGrid())).containsSubsequence(CATALOG_ISBNS);
	}

	@Test
	@UseCase(id = "UC-001", requirements = { "NFR-003" })
	void signed_in_member_reaches_the_catalog() {
		navigate(SearchCatalogView.class);

		assertThat(find(SearchCatalogView.class).exists()).isTrue();
	}

	@Test
	@WithMockUser(roles = "LIBRARIAN")
	@UseCase(id = "UC-001", requirements = { "NFR-003" })
	void signed_in_librarian_reaches_the_catalog() {
		navigate(SearchCatalogView.class);

		assertThat(find(SearchCatalogView.class).exists()).isTrue();
	}

	@Test
	@WithAnonymousUser
	@UseCase(id = "UC-001", requirements = { "NFR-003" })
	void catalog_requires_a_signed_in_user() {
		UI.getCurrent().navigate("catalog");

		assertThat(find(SearchCatalogView.class).exists()).isFalse();
		// NFR-003: the redirect to the sign-in screen happens in the browser and is
		// tested in
		// UC001SearchCatalogIT
	}

	private Grid<BookListItem> catalogGrid() {
		return find(Grid.class).id("catalog-grid");
	}

	private TextField searchField() {
		return find(TextField.class).withCaption("Search").single();
	}

	private void search(String term) {
		test(searchField()).setValue(term);
	}

	private List<String> titles(Grid<BookListItem> grid) {
		return column(grid, TITLE);
	}

	private List<String> isbns(Grid<BookListItem> grid) {
		return column(grid, ISBN);
	}

	private List<String> column(Grid<BookListItem> grid, int column) {
		return IntStream.range(0, test(grid).size()).mapToObj(row -> test(grid).getCellText(row, column)).toList();
	}

	private String availableCopiesOf(String isbn) {
		Grid<BookListItem> grid = catalogGrid();
		int row = isbns(grid).indexOf(isbn);
		assertThat(row).as("row of ISBN %s", isbn).isNotNegative();
		return test(grid).getCellText(row, AVAILABLE_COPIES);
	}

}
