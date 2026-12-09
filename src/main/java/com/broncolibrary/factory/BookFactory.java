package com.broncolibrary.factory;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.model.Book;

public abstract class BookFactory {
    public abstract Book createBook(BookBuilder builder);
}
