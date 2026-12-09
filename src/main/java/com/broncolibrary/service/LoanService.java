package com.broncolibrary.service;

import com.broncolibrary.model.*;
import com.broncolibrary.strategy.BorrowingStrategy;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class LoanService {
    private final LibraryData libraryData;
    private final ReservationService reservationService;
    private final Clock clock;

    public LoanService(LibraryData data, ReservationService reservations) {
        this(data, reservations, Clock.systemDefaultZone());
    }

    public LoanService(LibraryData data, ReservationService reservations, Clock clock) {
        libraryData = data;
        reservationService = reservations;
        this.clock = clock;
    }

    public Loan borrowBook(Member member, Book book) {
        BorrowingStrategy strategy = member.getBorrowingStrategy();
        if (countActiveLoans(member) >= strategy.getBorrowLimit())
            throw new IllegalStateException("Borrowing limit reached.");
        if (!reservationService.canBorrow(member, book))
            throw new IllegalStateException("Book unavailable for this member.");
        LocalDate today = LocalDate.now(clock);
        Loan loan = new Loan(UUID.randomUUID().toString(), book, member, today,
                today.plusDays(strategy.getLoanDays()), strategy.getDailyFineRate());
        book.borrow();
        libraryData.getLoans().add(loan);
        reservationService.fulfillReservation(member, book);
        return loan;
    }

    public BigDecimal returnBook(Member member, Book book) {
        Loan loan = findActiveLoan(member, book);
        LocalDate today = LocalDate.now(clock);
        BigDecimal fine = loan.calculateFine(today);
        if (today.isBefore(loan.getBorrowDate())) throw new IllegalStateException("Invalid return date.");
        boolean waiting = reservationService.hasWaitingReservations(book);
        book.returnBook(waiting);
        loan.close(today);
        if (waiting) reservationService.onBookReturned(book);
        return fine;
    }

    public List<Loan> getActiveLoans() { return libraryData.getLoans().stream().filter(Loan::isActive).toList(); }

    public List<Loan> getBorrowingHistory(String memberId) {
        return libraryData.getLoans().stream().filter(l -> l.getMember().getId().equals(memberId)).toList();
    }

    private long countActiveLoans(Member member) {
        return getActiveLoans().stream().filter(l -> l.getMember() == member).count();
    }

    private Loan findActiveLoan(Member member, Book book) {
        return getActiveLoans().stream().filter(l -> l.getMember() == member && l.getBook() == book)
                .findFirst().orElseThrow(() -> new IllegalStateException("Active loan not found."));
    }
}
