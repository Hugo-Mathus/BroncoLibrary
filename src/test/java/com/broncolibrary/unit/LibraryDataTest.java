package com.broncolibrary.unit;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.factory.TextbookFactory;
import com.broncolibrary.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LibraryDataTest {
    @Test void collectionsCannotBeModifiedThroughGetters() {
        LibraryData data = new LibraryData();
        Book book = new BookBuilder().setId("B1").setIsbn("I1")
                .setTitle("Title").setAuthor("Author").build(new TextbookFactory());
        data.addBook(book);
        assertSame(book, data.getBooks().get(0));
        assertThrows(UnsupportedOperationException.class, () -> data.getBooks().clear());
        assertThrows(UnsupportedOperationException.class, () -> data.getMembers().add(null));
        assertThrows(UnsupportedOperationException.class, () -> data.getLoans().add(null));
        assertThrows(UnsupportedOperationException.class, () -> data.getReservations().add(null));
        assertEquals(1, data.getBooks().size());
    }
}
