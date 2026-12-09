package com.broncolibrary.factory;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.model.Novel;
import com.broncolibrary.model.Book;

public final class NovelFactory extends BookFactory {
    @Override public Book createBook(BookBuilder builder) {
        return new Novel(builder);
    }
}
