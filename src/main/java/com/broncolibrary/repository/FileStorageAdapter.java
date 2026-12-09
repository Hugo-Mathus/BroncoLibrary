package com.broncolibrary.repository;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.factory.*;
import com.broncolibrary.model.*;
import com.broncolibrary.state.*;
import com.broncolibrary.strategy.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public final class FileStorageAdapter implements LibraryRepository {
    private final FileStorage storage;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public FileStorageAdapter(FileStorage storage) { this.storage = storage; }

    @Override public void save(LibraryData data) { storage.write(serialize(data)); }

    @Override public LibraryData load() {
        return storage.exists() ? deserialize(storage.read()) : new LibraryData();
    }

    // Store explicit type tags and IDs rather than serializing the domain object graph.
    private record BookRow(String id, String isbn, String title, String author, String publisher,
                           int year, String type, String state, boolean archived) {}
    private record MemberRow(String id, String name, String email, String type, List<String> notifications) {}
    private record LoanRow(String id, String bookId, String memberId, String borrowed, String due,
                           String returned, BigDecimal rate) {}
    private record ReservationRow(String id, String bookId, String memberId, String date, String status) {}
    private record Snapshot(int version, List<BookRow> books, List<MemberRow> members,
                            List<LoanRow> loans, List<ReservationRow> reservations) {}

    private String serialize(LibraryData data) {
        return gson.toJson(new Snapshot(1,
                data.getBooks().stream().map(b -> new BookRow(b.getId(), b.getIsbn(), b.getTitle(),
                        b.getAuthor(), b.getPublisher(), b.getPublicationYear(), b.getClass().getSimpleName(),
                        b.getState().getStatus(), b.isArchived())).toList(),
                data.getMembers().stream().map(m -> new MemberRow(m.getId(), m.getName(), m.getEmail(),
                        m.getBorrowingStrategy().getClass().getSimpleName(), m.getNotifications())).toList(),
                data.getLoans().stream().map(l -> new LoanRow(l.getId(), l.getBook().getId(), l.getMember().getId(),
                        l.getBorrowDate().toString(), l.getDueDate().toString(),
                        l.isActive() ? null : l.getReturnDate().toString(), l.getDailyFineRate())).toList(),
                data.getReservations().stream().map(r -> new ReservationRow(r.getId(), r.getBook().getId(),
                        r.getMember().getId(), r.getReservationDate().toString(), r.getStatus().name())).toList()));
    }

    private LibraryData deserialize(String content) {
        try {
            Snapshot snapshot = parseSnapshot(content);
            LibraryData data = new LibraryData();
            Map<String, Book> books = restoreBooks(snapshot, data);
            Map<String, Member> members = restoreMembers(snapshot, data);
            restoreLoans(snapshot, data, books, members);
            restoreReservations(snapshot, data, books, members);
            return data;
        } catch (RuntimeException e) {
            throw new IllegalStateException("Invalid library data; original file was not overwritten.", e);
        }
    }

    private Snapshot parseSnapshot(String content) {
        Snapshot snapshot = gson.fromJson(content, Snapshot.class);
        if (snapshot == null || snapshot.version() != 1)
            throw new IllegalArgumentException("Unsupported data format.");
        return snapshot;
    }

    private Map<String, Book> restoreBooks(Snapshot snapshot, LibraryData data) {
        Map<String, Book> books = new HashMap<>();
        for (BookRow row : snapshot.books()) {
            BookFactory factory = switch (row.type()) {
                case "Textbook" -> new TextbookFactory();
                case "Novel" -> new NovelFactory();
                case "Magazine" -> new MagazineFactory();
                default -> throw new IllegalArgumentException("Unknown book type.");
            };
            Book book = new BookBuilder().setId(row.id()).setIsbn(row.isbn()).setTitle(row.title())
                    .setAuthor(row.author()).setPublisher(row.publisher()).setPublicationYear(row.year()).build(factory);
            book.setState(switch (row.state()) {
                case "AVAILABLE" -> new AvailableState();
                case "BORROWED" -> new BorrowedState();
                case "RESERVED" -> new ReservedState();
                default -> throw new IllegalArgumentException("Unknown book state.");
            });
            if (row.archived()) book.archive();
            if (books.putIfAbsent(book.getId(), book) != null) throw new IllegalArgumentException("Duplicate book.");
            data.getBooks().add(book);
        }
        return books;
    }

    private Map<String, Member> restoreMembers(Snapshot snapshot, LibraryData data) {
        Map<String, Member> members = new HashMap<>();
        for (MemberRow row : snapshot.members()) {
            BorrowingStrategy strategy = switch (row.type()) {
                case "StudentBorrowingStrategy" -> new StudentBorrowingStrategy();
                case "FacultyBorrowingStrategy" -> new FacultyBorrowingStrategy();
                default -> throw new IllegalArgumentException("Unknown borrowing policy.");
            };
            Member member = new Member(row.id(), row.name(), row.email(), strategy);
            row.notifications().forEach(member::update);
            if (members.putIfAbsent(member.getId(), member) != null) throw new IllegalArgumentException("Duplicate member.");
            data.getMembers().add(member);
        }
        return members;
    }

    private void restoreLoans(Snapshot snapshot, LibraryData data,
                              Map<String, Book> books, Map<String, Member> members) {
        for (LoanRow row : snapshot.loans()) {
            Loan loan = new Loan(row.id(), books.get(row.bookId()), members.get(row.memberId()),
                    LocalDate.parse(row.borrowed()), LocalDate.parse(row.due()), row.rate());
            if (row.returned() != null) loan.close(LocalDate.parse(row.returned()));
            data.getLoans().add(loan);
        }
    }

    private void restoreReservations(Snapshot snapshot, LibraryData data,
                                     Map<String, Book> books, Map<String, Member> members) {
        for (ReservationRow row : snapshot.reservations()) {
            Reservation r = new Reservation(row.id(), books.get(row.bookId()), members.get(row.memberId()),
                    LocalDate.parse(row.date()));
            switch (ReservationStatus.valueOf(row.status())) {
                case READY -> r.markReady();
                case FULFILLED -> { r.markReady(); r.fulfill(); }
                case CANCELLED -> r.cancel();
                case WAITING -> { }
            }
            data.getReservations().add(r);
        }
    }
}
