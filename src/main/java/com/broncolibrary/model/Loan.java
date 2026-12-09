package com.broncolibrary.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class Loan {
    private final String id;
    private final Book book;
    private final Member member;
    private final LocalDate borrowDate, dueDate;
    private final BigDecimal dailyFineRate;
    private LocalDate returnDate;

    public Loan(String id, Book book, Member member, LocalDate borrowDate, LocalDate dueDate, BigDecimal dailyFineRate) {
        this.id = Objects.requireNonNull(id);
        this.book = Objects.requireNonNull(book);
        this.member = Objects.requireNonNull(member);
        this.borrowDate = Objects.requireNonNull(borrowDate);
        this.dueDate = Objects.requireNonNull(dueDate);
        this.dailyFineRate = Objects.requireNonNull(dailyFineRate);
        if (dueDate.isBefore(borrowDate) || dailyFineRate.signum() < 0)
            throw new IllegalArgumentException("Invalid loan policy.");
    }

    public String getId() { return id; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BigDecimal getDailyFineRate() { return dailyFineRate; }
    public boolean isActive() { return returnDate == null; }

    public BigDecimal calculateFine(LocalDate date) {
        LocalDate effective = isActive() ? date : returnDate;
        long days = Math.max(0, ChronoUnit.DAYS.between(dueDate, effective));
        return dailyFineRate.multiply(BigDecimal.valueOf(days));
    }

    public void close(LocalDate date) {
        if (!isActive()) throw new IllegalStateException("Loan already closed.");
        if (date.isBefore(borrowDate)) throw new IllegalArgumentException("Invalid return date.");
        returnDate = date;
    }

    @Override public String toString() {
        return id + " | " + member.getId() + " | " + book.getTitle() + " | due " + dueDate
            + (isActive() ? " | ACTIVE" : " | returned " + returnDate);
    }
}
