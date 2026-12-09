package com.broncolibrary.unit;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.config.LibraryConfiguration;
import com.broncolibrary.factory.*;
import com.broncolibrary.model.*;
import com.broncolibrary.observer.ReservationNotifier;
import com.broncolibrary.strategy.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class DesignPatternsTest {
    private BookBuilder builder() {
        return new BookBuilder().setId("B1").setIsbn("123").setTitle("Clean Code").setAuthor("Martin");
    }

    @Test void factoriesAndBuilder() {
        assertInstanceOf(Textbook.class, builder().build(new TextbookFactory()));
        assertInstanceOf(Novel.class, builder().build(new NovelFactory()));
        assertInstanceOf(Magazine.class, builder().build(new MagazineFactory()));
        Book book = builder().setPublicationYear(2008).build(new TextbookFactory());
        assertEquals("Clean Code", book.getTitle());
        assertEquals(2008, book.getPublicationYear());
        assertEquals("", book.getPublisher());
        assertThrows(IllegalArgumentException.class, () -> new BookBuilder().build(new NovelFactory()));
    }

    @Test void singletonAndStrategies() {
        assertSame(LibraryConfiguration.getInstance(), LibraryConfiguration.getInstance());
        BorrowingStrategy student = new StudentBorrowingStrategy(), faculty = new FacultyBorrowingStrategy();
        assertEquals(5, student.getBorrowLimit());
        assertEquals(10, faculty.getBorrowLimit());
        assertEquals(14, student.getLoanDays());
        assertEquals(30, faculty.getLoanDays());
        assertEquals(new BigDecimal("0.50"), student.getDailyFineRate());
        assertEquals(new BigDecimal("0.25"), faculty.getDailyFineRate());
    }

    @Test void observerDeliveryAndUnsubscribe() {
        ReservationNotifier notifier = new ReservationNotifier();
        Member a = new Member("A", "Alice", "a@example.com", new StudentBorrowingStrategy());
        Member b = new Member("B", "Bob", "b@example.com", new FacultyBorrowingStrategy());
        notifier.subscribe("B1", a);
        notifier.subscribe("B1", a);
        notifier.subscribe("B1", b);
        notifier.notifyObserver("B2", a, "wrong book");
        notifier.notifyObserver("B1", a, "Ready");
        notifier.unsubscribe("B1", a);
        notifier.notifyObserver("B1", a, "ignored");
        assertEquals(java.util.List.of("Ready"), a.getNotifications());
        assertTrue(b.getNotifications().isEmpty());
    }

    @Test void fineStopsAtReturnDate() {
        LocalDate today = LocalDate.of(2026, 12, 1);
        Member member = new Member("M", "Member", "m@example.com", new StudentBorrowingStrategy());
        Loan loan = new Loan("L", builder().build(new TextbookFactory()), member, today, today.plusDays(14),
                new BigDecimal("0.50"));
        assertEquals(new BigDecimal("0.00"), loan.calculateFine(today));
        loan.close(today.plusDays(18));
        assertEquals(new BigDecimal("2.00"), loan.calculateFine(today.plusDays(100)));
    }
}
