package com.broncolibrary.state;

import com.broncolibrary.model.Book;

public interface BookState {
    void borrow(Book book);
    void returnBook(Book book, boolean hasReservations);
    void releaseReservation(Book book);
    boolean canBorrow(boolean hasReadyReservation);
    BookStatus getBookStatus();
    default String getStatus() { return getBookStatus().name(); }
}
