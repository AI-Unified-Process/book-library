package ai.unified.process.demo.book.library.loan.domain;

import java.time.LocalDateTime;

public record ActiveLoan(long id, String title, String author, LocalDateTime borrowedAt) {
}
