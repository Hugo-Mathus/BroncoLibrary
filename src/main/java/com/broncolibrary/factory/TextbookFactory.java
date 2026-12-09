package com.broncolibrary.factory;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.model.Textbook;
import com.broncolibrary.model.Book;

public final class TextbookFactory extends BookFactory {
    @Override public Book createBook(BookBuilder builder) {
        return new Textbook(builder);
    }
}
