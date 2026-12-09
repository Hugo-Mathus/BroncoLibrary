package com.broncolibrary.unit;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.factory.TextbookFactory;
import com.broncolibrary.model.Book;
import com.broncolibrary.state.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookStateTest {
    private Book book() {
        return new BookBuilder().setId("B1").setIsbn("ISBN1").setTitle("Clean Code")
                .setAuthor("Robert Martin").build(new TextbookFactory());
    }

    @Test void testInitialState() { assertInstanceOf(AvailableState.class, book().getState()); }
    @Test void borrowAndReturn() {
        Book book = book();
        book.borrow();
        assertInstanceOf(BorrowedState.class, book.getState());
        book.returnBook(false);
        assertInstanceOf(AvailableState.class, book.getState());
    }
    @Test void reservationTransitions() {
        Book book = book();
        book.borrow();
        book.returnBook(true);
        assertInstanceOf(ReservedState.class, book.getState());
        book.borrow();
        book.returnBook(true);
        book.releaseReservation();
        assertInstanceOf(AvailableState.class, book.getState());
    }
    @Test void rejectsInvalidOperations() {
        Book book = book();
        assertThrows(IllegalStateException.class, () -> book.returnBook(false));
        assertThrows(IllegalStateException.class, book::releaseReservation);
        book.borrow();
        assertThrows(IllegalStateException.class, book::borrow);
        assertThrows(IllegalStateException.class, book::releaseReservation);
    }
    @Test void borrowingEligibilityIsDelegatedToState() {
        assertTrue(new AvailableState().canBorrow(false));
        assertTrue(new AvailableState().canBorrow(true));
        assertFalse(new BorrowedState().canBorrow(false));
        assertFalse(new BorrowedState().canBorrow(true));
        assertFalse(new ReservedState().canBorrow(false));
        assertTrue(new ReservedState().canBorrow(true));
    }
}
