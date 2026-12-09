package com.broncolibrary.service;

import com.broncolibrary.model.*;
import com.broncolibrary.state.BookStatus;
import java.util.*;

public final class CatalogService {
    private final LibraryData libraryData;
    public CatalogService(LibraryData data) { libraryData = data; }

    public void addBook(Book book) {
        Objects.requireNonNull(book);
        if (book.isArchived() || book.getState().getBookStatus() != BookStatus.AVAILABLE)
            throw new IllegalArgumentException("New book must be available.");
        if (libraryData.getBooks().stream().anyMatch(b -> b.getId().equals(book.getId())))
            throw new IllegalArgumentException("Duplicate book ID.");
        libraryData.getBooks().add(book);
    }

    public Book findBook(String id) {
        return getAllBooks().stream().filter(b -> b.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));
    }

    public void removeBook(String id) {
        Book book = findBook(id);
        if (libraryData.getLoans().stream().anyMatch(l -> l.getBook() == book && l.isActive())
                || libraryData.getReservations().stream().anyMatch(r -> r.getBook() == book && r.isActive()))
            throw new IllegalStateException("Book has active loans or reservations.");
        book.archive();
    }

    public List<Book> getAllBooks() {
        return libraryData.getBooks().stream().filter(b -> !b.isArchived()).toList();
    }

    public List<Book> searchBooks(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        return getAllBooks().stream().filter(b -> b.getTitle().toLowerCase(Locale.ROOT).contains(q)
                || b.getAuthor().toLowerCase(Locale.ROOT).contains(q)
                || b.getIsbn().toLowerCase(Locale.ROOT).contains(q)).toList();
    }
}
