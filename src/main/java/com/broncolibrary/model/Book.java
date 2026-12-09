package com.broncolibrary.model;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.state.*;
import java.util.Objects;

public abstract class Book {
    private final String id, isbn, title, author, publisher;
    private final int publicationYear;
    private BookState state = new AvailableState();
    private boolean archived;

    protected Book(BookBuilder builder) {
        builder.validate();
        id = builder.getId().trim();
        isbn = builder.getIsbn().trim();
        title = builder.getTitle().trim();
        author = builder.getAuthor().trim();
        publisher = builder.getPublisher();
        publicationYear = builder.getPublicationYear();
    }

    public String getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getPublisher() { return publisher; }
    public int getPublicationYear() { return publicationYear; }
    public BookState getState() { return state; }
    public void setState(BookState state) { this.state = Objects.requireNonNull(state); }
    public boolean isArchived() { return archived; }
    public void archive() {
        if (!(state instanceof AvailableState)) throw new IllegalStateException("Book is unavailable.");
        archived = true;
    }
    public void borrow() {
        if (archived) throw new IllegalStateException("Book is removed from catalog.");
        state.borrow(this);
    }
    public void returnBook(boolean hasReservations) { state.returnBook(this, hasReservations); }
    public void releaseReservation() { state.releaseReservation(this); }

    @Override public String toString() {
        return id + " | " + title + " | " + author + " | " + state.getStatus();
    }
}
