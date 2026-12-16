package ai.unified.process.demo.book.library.catalog.domain;

public record BookListItem(long id, String title, String author, String isbn, int availableCopies) {
}
