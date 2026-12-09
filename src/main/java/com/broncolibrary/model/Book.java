package com.broncolibrary.model;

import com.broncolibrary.state.BookState;
import com.broncolibrary.state.AvailableState;

public abstract class Book {

    private BookState state = new AvailableState();

    public BookState getState() {
        return state;
    }
}