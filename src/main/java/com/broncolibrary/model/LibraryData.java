package com.broncolibrary.model;

import java.util.*;

public final class LibraryData {
    private final List<Book> books = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public void addBook(Book value) { books.add(Objects.requireNonNull(value)); }
    public List<Book> getBooks() { return List.copyOf(books); }
    public void addMember(Member value) { members.add(Objects.requireNonNull(value)); }
    public List<Member> getMembers() { return List.copyOf(members); }
    public void addLoan(Loan value) { loans.add(Objects.requireNonNull(value)); }
    public List<Loan> getLoans() { return List.copyOf(loans); }
    public void addReservation(Reservation value) { reservations.add(Objects.requireNonNull(value)); }
    public List<Reservation> getReservations() { return List.copyOf(reservations); }
}
