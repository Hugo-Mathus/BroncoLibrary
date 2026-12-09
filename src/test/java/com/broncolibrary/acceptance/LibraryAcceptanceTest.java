package com.broncolibrary.acceptance;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.facade.LibraryFacade;
import com.broncolibrary.factory.TextbookFactory;
import com.broncolibrary.model.*;
import com.broncolibrary.repository.*;
import com.broncolibrary.strategy.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class LibraryAcceptanceTest {
    @TempDir Path directory;
    private final Clock start = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    private LibraryFacade open(Clock clock) {
        return new LibraryFacade(new FileStorageAdapter(new FileStorage(directory.resolve("library-data.json"))), clock);
    }
    private Book book(String id) {
        return new BookBuilder().setId(id).setIsbn("ISBN").setTitle("Clean Code").setAuthor("Martin").build(new TextbookFactory());
    }
    private Member member(String id) {
        return new Member(id, id, id + "@example.com", new StudentBorrowingStrategy());
    }
    @Test void fullLoanReservationAndRestart() {
        LibraryFacade f = open(start);
        f.addBook(book("B1"));
        for (String id : new String[]{"A", "B", "C"}) f.registerMember(member(id));
        assertEquals(1, f.searchBooks("clean").size());
        Loan loan = f.borrowBook("A", "B1");
        assertEquals(LocalDate.of(2026, 12, 15), loan.getDueDate());
        f.reserveBook("B", "B1");
        f.reserveBook("C", "B1");
        assertThrows(IllegalStateException.class, () -> f.reserveBook("B", "B1"));
        LibraryFacade later = open(Clock.offset(start, Duration.ofDays(18)));
        assertEquals(new BigDecimal("2.00"), later.returnBook("A", "B1"));
        assertEquals("RESERVED", later.getAllBooks().get(0).getState().getStatus());
        assertEquals(1, later.getNotifications("B").size());
        assertTrue(later.getNotifications("C").isEmpty());
        assertThrows(IllegalStateException.class, () -> later.borrowBook("C", "B1"));
        LibraryFacade restarted = open(Clock.offset(start, Duration.ofDays(18)));
        restarted.borrowBook("B", "B1");
        restarted.returnBook("B", "B1");
        assertEquals(1, restarted.getNotifications("C").size());
        restarted.cancelReservation("C", "B1");
        assertEquals("AVAILABLE", restarted.getAllBooks().get(0).getState().getStatus());
        assertFalse(restarted.getBorrowingHistory("A").get(0).isActive());
        restarted.removeBook("B1");
        LibraryFacade finalRestart = open(start);
        assertTrue(finalRestart.getAllBooks().isEmpty());
        assertEquals("Clean Code", finalRestart.getBorrowingHistory("A").get(0).getBook().getTitle());
    }

    @Test void limitsAndInvalidRequests() {
        LibraryFacade f = open(start);
        f.registerMember(member("S"));
        f.registerMember(new Member("F", "Faculty", "f@example.com", new FacultyBorrowingStrategy()));
        for (int i = 1; i <= 6; i++) f.addBook(book("B" + i));
        for (int i = 1; i <= 5; i++) f.borrowBook("S", "B" + i);
        assertThrows(IllegalStateException.class, () -> f.borrowBook("S", "B6"));
        assertThrows(IllegalStateException.class, () -> f.returnBook("F", "B1"));
        assertThrows(IllegalStateException.class, () -> f.removeBook("B1"));
        assertThrows(IllegalArgumentException.class, () -> f.borrowBook("missing", "B6"));
        assertThrows(IllegalArgumentException.class, () -> f.borrowBook("F", "missing"));
        assertThrows(IllegalStateException.class, () -> f.reserveBook("F", "B6"));
        assertEquals(LocalDate.of(2026, 12, 31), f.borrowBook("F", "B6").getDueDate());
        assertEquals(6, open(start).getActiveLoans().size());
    }

    @Test void cancellationPromotesNextObserver() {
        LibraryFacade f = open(start);
        f.addBook(book("B1"));
        for (String id : new String[]{"A", "B", "C"}) f.registerMember(member(id));
        f.borrowBook("A", "B1");
        f.reserveBook("B", "B1");
        f.reserveBook("C", "B1");
        f.returnBook("A", "B1");
        f.cancelReservation("B", "B1");
        assertEquals(1, f.getNotifications("C").size());
        assertEquals(ReservationStatus.READY, f.getReservations().get(1).getStatus());
        assertEquals("RESERVED", f.getAllBooks().get(0).getState().getStatus());
    }

    @Test void corruptStorageFailsWithoutOverwrite() throws Exception {
        Path path = directory.resolve("library-data.json");
        Files.writeString(path, "not json");
        assertThrows(IllegalStateException.class, () -> open(start));
        assertEquals("not json", Files.readString(path));
    }
}
