package com.broncolibrary.builder;

import com.broncolibrary.factory.BookFactory;
import com.broncolibrary.model.Book;
import java.util.Objects;

public final class BookBuilder {
    private String id, isbn, title, author;
    private String publisher = "";
    private int publicationYear;

    public BookBuilder setId(String value) { id = value; return this; }
    public BookBuilder setIsbn(String value) { isbn = value; return this; }
    public BookBuilder setTitle(String value) { title = value; return this; }
    public BookBuilder setAuthor(String value) { author = value; return this; }
    public BookBuilder setPublisher(String value) { publisher = Objects.requireNonNull(value); return this; }
    public BookBuilder setPublicationYear(int value) { publicationYear = value; return this; }

    public String getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getPublisher() { return publisher; }
    public int getPublicationYear() { return publicationYear; }

    public Book build(BookFactory factory) {
        validate();
        return Objects.requireNonNull(factory).createBook(this);
    }

    public void validate() {
        required(id, "ID");
        required(isbn, "ISBN");
        required(title, "Title");
        required(author, "Author");
        if (publicationYear < 0 || publicationYear > 9999)
            throw new IllegalArgumentException("Invalid publication year.");
    }

    private static void required(String value, String label) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(label + " is required.");
    }
}
