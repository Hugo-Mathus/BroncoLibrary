package com.broncolibrary.service;

import com.broncolibrary.model.*;
import com.broncolibrary.state.BookStatus;
import com.broncolibrary.observer.ReservationNotifier;
import java.time.*;
import java.util.*;

public final class ReservationService {
    private final LibraryData libraryData;
    private final ReservationNotifier notifier;
    private final Clock clock;

    public ReservationService(LibraryData data, ReservationNotifier notifier) {
        this(data, notifier, Clock.systemDefaultZone());
    }

    public ReservationService(LibraryData data, ReservationNotifier notifier, Clock clock) {
        libraryData = data;
        this.notifier = notifier;
        this.clock = clock;
        for (Reservation r : data.getReservations()) {
            if (r.isActive()) notifier.subscribe(r.getBook().getId(), r.getMember());
        }
    }

    public Reservation reserveBook(Member member, Book book) {
        if (book.isArchived() || book.getState().getBookStatus() == BookStatus.AVAILABLE)
            throw new IllegalStateException("Book is not eligible for reservation.");
        if (getReservations(book).stream().anyMatch(r -> r.getMember() == member && r.isActive())
                || libraryData.getLoans().stream().anyMatch(l -> l.getBook() == book && l.getMember() == member && l.isActive()))
            throw new IllegalStateException("Member already holds or reserved this book.");
        Reservation reservation = new Reservation(UUID.randomUUID().toString(), book, member, LocalDate.now(clock));
        libraryData.getReservations().add(reservation);
        notifier.subscribe(book.getId(), member);
        return reservation;
    }

    public List<Reservation> getReservations() { return List.copyOf(libraryData.getReservations()); }

    public List<Reservation> getReservations(Book book) {
        return libraryData.getReservations().stream().filter(r -> r.getBook() == book).toList();
    }

    private Optional<Reservation> findNextReservation(Book book) {
        return getReservations(book).stream().filter(r -> r.getStatus() == ReservationStatus.WAITING).findFirst();
    }

    public boolean hasWaitingReservations(Book book) { return findNextReservation(book).isPresent(); }

    public boolean canBorrow(Member member, Book book) {
        if (book.isArchived()) return false;
        return switch (book.getState().getBookStatus()) {
            case AVAILABLE -> true;
            case RESERVED -> getReservations(book).stream().anyMatch(r -> r.getMember() == member
                    && r.getStatus() == ReservationStatus.READY);
            case BORROWED -> false;
        };
    }

    public void fulfillReservation(Member member, Book book) {
        getReservations(book).stream().filter(r -> r.getMember() == member
                && r.getStatus() == ReservationStatus.READY).findFirst().ifPresent(r -> {
                    r.fulfill();
                    notifier.unsubscribe(book.getId(), member);
                });
    }

    public void onBookReturned(Book book) { findNextReservation(book).ifPresent(this::makeReady); }

    private void makeReady(Reservation reservation) {
        reservation.markReady();
        Book book = reservation.getBook();
        notifier.notifyObserver(book.getId(), reservation.getMember(),
                "Your reserved book, " + book.getTitle() + ", is now available for collection.");
    }

    public void cancelReservation(Member member, Book book) {
        Reservation reservation = getReservations(book).stream()
                .filter(r -> r.getMember() == member && r.isActive()).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Active reservation not found."));
        boolean ready = reservation.getStatus() == ReservationStatus.READY;
        reservation.cancel();
        notifier.unsubscribe(book.getId(), member);
        if (ready) {
            Optional<Reservation> next = findNextReservation(book);
            if (next.isPresent()) makeReady(next.get());
            else book.releaseReservation();
        }
    }
}
