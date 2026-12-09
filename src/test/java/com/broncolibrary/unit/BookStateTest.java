package com.broncolibrary.unit;

import com.broncolibrary.model.Book;
import com.broncolibrary.model.Textbook;
import com.broncolibrary.state.AvailableState;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BookStateTest {

    @Test
    public void testInitialState() {
        Book book = new Textbook();
        assertInstanceOf(AvailableState.class, book.getState());
    }
}