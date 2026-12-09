package com.broncolibrary.model;

import com.broncolibrary.state.BookState;

public abstract class Book {

    private BookState state;

    public BookState getState() {
        return state;
    }
}