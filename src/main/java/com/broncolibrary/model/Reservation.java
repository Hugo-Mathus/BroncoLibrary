package com.broncolibrary.model;

import java.time.LocalDate;
import java.util.Objects;

public final class Reservation {
    private final String id;
    private final Book book;
    private final Member member;
    private final LocalDate reservationDate;
    private ReservationStatus status = ReservationStatus.WAITING;

    public Reservation(String id, Book book, Member member, LocalDate date) {
        this.id = Objects.requireNonNull(id);
        this.book = Objects.requireNonNull(book);
        this.member = Objects.requireNonNull(member);
        this.reservationDate = Objects.requireNonNull(date);
    }

    public String getId() { return id; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getReservationDate() { return reservationDate; }
    public ReservationStatus getStatus() { return status; }
    public boolean isActive() { return status == ReservationStatus.WAITING || status == ReservationStatus.READY; }

    public void markReady() {
        if (status != ReservationStatus.WAITING) throw new IllegalStateException("Reservation not waiting.");
        status = ReservationStatus.READY;
    }

    public void fulfill() {
        if (status != ReservationStatus.READY) throw new IllegalStateException("Reservation not ready.");
        status = ReservationStatus.FULFILLED;
    }

    public void cancel() {
        if (!isActive()) throw new IllegalStateException("Reservation is closed.");
        status = ReservationStatus.CANCELLED;
    }

    @Override public String toString() {
        return id + " | " + member.getId() + " | " + book.getTitle() + " | " + status;
    }
}
