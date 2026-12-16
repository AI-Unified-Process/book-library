package ai.unified.process.demo.book.library.catalog.ui;

import ai.unified.process.demo.book.library.catalog.domain.BookFilter;
import ai.unified.process.demo.book.library.catalog.domain.BookListItem;
import ai.unified.process.demo.book.library.catalog.domain.BookService;
import ai.unified.process.demo.book.library.core.ui.components.Notifier;
import ai.unified.process.demo.book.library.loan.domain.BorrowedBook;
import ai.unified.process.demo.book.library.loan.domain.BusinessRuleException;
import ai.unified.process.demo.book.library.loan.domain.LoanService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

/**
 * UC-001 Search Catalog. Also the start of UC-002 Borrow Book: a member selects a book
 * and asks to borrow it.
 */
@RolesAllowed({ "MEMBER", "LIBRARIAN" })
@Route("catalog")
@PageTitle("Search Catalog")
@Menu(title = "Catalog", order = 1, icon = "vaadin:book")
public class SearchCatalogView extends VerticalLayout {

	static final String EMPTY_CATALOG_MESSAGE = "The catalog contains no books yet.";

	static final String NO_MATCH_MESSAGE = "No books match your search.";

	private final transient BookService bookService;

	private final transient LoanService loanService;

	private final transient AuthenticationContext authContext;

	private final TextField search = new TextField("Search");

	private final Grid<BookListItem> grid = new Grid<>(BookListItem.class, false);

	public SearchCatalogView(BookService bookService, LoanService loanService, AuthenticationContext authContext) {
		this.bookService = bookService;
		this.loanService = loanService;
		this.authContext = authContext;

		setSizeFull();

		search.setId("catalog-search");
		search.setPlaceholder("Title, author, or ISBN");
		search.setPrefixComponent(VaadinIcon.SEARCH.create());
		search.setClearButtonVisible(true);
		search.setValueChangeMode(ValueChangeMode.LAZY);
		search.setWidth("24rem");
		search.addValueChangeListener(_ -> refresh());

		grid.setId("catalog-grid");
		grid.addColumn(BookListItem::title).setHeader("Title").setKey("title").setFlexGrow(3);
		grid.addColumn(BookListItem::author).setHeader("Author").setKey("author").setFlexGrow(2);
		grid.addColumn(BookListItem::isbn).setHeader("ISBN").setKey("isbn").setAutoWidth(true).setFlexGrow(0);
		grid.addColumn(BookListItem::availableCopies)
			.setHeader("Available Copies")
			.setKey("availableCopies")
			.setTextAlign(ColumnTextAlign.END)
			.setAutoWidth(true)
			.setFlexGrow(0);
		grid.setItems(query -> this.bookService.list(query.getOffset(), query.getLimit(), filter()).stream(),
				_ -> this.bookService.count(filter()));
		grid.setSizeFull();

		var toolbar = new HorizontalLayout(search, createBorrowButton());
		toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);

		add(toolbar, grid);
		setFlexGrow(1, grid);
		updateEmptyStateText();
	}

	private BookFilter filter() {
		return new BookFilter(search.getValue());
	}

	private void refresh() {
		updateEmptyStateText();
		grid.getDataProvider().refreshAll();
	}

	/**
	 * A1 when no search term is entered (BR-002 lists all books, so none exist), A2 when
	 * a search term matches no book.
	 */
	private void updateEmptyStateText() {
		grid.setEmptyStateText(search.getValue().isBlank() ? EMPTY_CATALOG_MESSAGE : NO_MATCH_MESSAGE);
	}

	// UC-002 step 1: the member selects a book and asks to borrow it.
	private Button createBorrowButton() {
		var borrow = new Button("Borrow", _ -> grid.asSingleSelect().getOptionalValue().ifPresent(this::borrow));
		borrow.setEnabled(false);
		grid.asSingleSelect().addValueChangeListener(event -> borrow.setEnabled(event.getValue() != null));
		borrow.setVisible(authContext.hasRole("MEMBER"));
		return borrow;
	}

	// UC-002 step 6, A1 to A3: the outcome with the message of the specification.
	private void borrow(BookListItem book) {
		try {
			BorrowedBook borrowed = loanService.borrow(book.id());
			Notifier.success("You borrowed " + borrowed.title() + ".");
			grid.getDataProvider().refreshAll();
		}
		catch (BusinessRuleException e) {
			Notifier.error(e.getMessage());
		}
	}

}
