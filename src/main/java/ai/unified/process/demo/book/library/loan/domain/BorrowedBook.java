package ai.unified.process.demo.book.library.loan.domain;

public record BorrowedBook(long bookId, String title, int availableCopies) {
}
