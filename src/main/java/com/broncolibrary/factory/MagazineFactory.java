package com.broncolibrary.factory;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.model.Magazine;
import com.broncolibrary.model.Book;

public final class MagazineFactory extends BookFactory {
    @Override public Book createBook(BookBuilder builder) {
        return new Magazine(builder);
    }
}
