package ai.unified.process.demo.book.library.loan.ui;

import ai.unified.process.demo.book.library.core.ui.components.Notifier;
import ai.unified.process.demo.book.library.loan.domain.ActiveLoan;
import ai.unified.process.demo.book.library.loan.domain.LoanService;
import ai.unified.process.demo.book.library.loan.domain.ReturnedBook;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;

/**
 * UC-003 Return Book.
 */
@RolesAllowed("MEMBER")
@Route("return-book")
@PageTitle("Return Book")
@Menu(title = "Return Book", order = 2, icon = "vaadin:arrow-backward")
public class ReturnBookView extends VerticalLayout {

	static final String NO_ACTIVE_LOAN_MESSAGE = "You have no books at home.";

	private static final DateTimeFormatter BORROWED_AT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final transient LoanService loanService;

	private final Grid<ActiveLoan> grid = new Grid<>(ActiveLoan.class, false);

	public ReturnBookView(LoanService loanService) {
		this.loanService = loanService;

		setSizeFull();

		// UC-003 step 2: the active loans with title, author, and date and time of
		// borrowing
		grid.setId("loan-grid");
		grid.addColumn(ActiveLoan::title).setHeader("Title").setKey("title").setFlexGrow(3);
		grid.addColumn(ActiveLoan::author).setHeader("Author").setKey("author").setFlexGrow(2);
		grid.addColumn(loan -> BORROWED_AT_FORMAT.format(loan.borrowedAt()))
			.setHeader("Borrowed At")
			.setKey("borrowedAt")
			.setAutoWidth(true)
			.setFlexGrow(0);
		// A1: the member has no active loan
		grid.setEmptyStateText(NO_ACTIVE_LOAN_MESSAGE);
		grid.setSizeFull();

		// UC-003 step 3: the member selects a book from their active loans and asks to
		// return it.
		var returnButton = new Button("Return",
				_ -> grid.asSingleSelect().getOptionalValue().ifPresent(this::returnBook));
		returnButton.setEnabled(false);
		grid.asSingleSelect().addValueChangeListener(event -> returnButton.setEnabled(event.getValue() != null));

		add(returnButton, grid);
		setFlexGrow(1, grid);
		refresh();
	}

	// UC-003 step 5: the message and the active loans without the returned book.
	private void returnBook(ActiveLoan loan) {
		ReturnedBook returned = loanService.returnBook(loan.id());
		Notifier.success("You returned " + returned.title() + ".");
		refresh();
	}

	private void refresh() {
		grid.setItems(loanService.activeLoans());
	}

}
