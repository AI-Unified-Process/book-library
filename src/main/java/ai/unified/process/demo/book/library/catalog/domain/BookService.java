package ai.unified.process.demo.book.library.catalog.domain;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookService {

	private final BookRepository repository;

	public BookService(BookRepository repository) {
		this.repository = repository;
	}

	/**
	 * UC-001 steps 2 and 4, A3: lists the books that match the filter, one page at a
	 * time, with their available copies, sorted by title.
	 */
	public List<BookListItem> list(int offset, int limit, BookFilter filter) {
		return repository.findAll(filter, offset, limit);
	}

	/**
	 * UC-001 steps 2 and 4, A1, A2: counts the books that match the filter; zero leads to
	 * the empty-catalog or the no-match message.
	 */
	public int count(BookFilter filter) {
		return repository.count(filter);
	}

}
