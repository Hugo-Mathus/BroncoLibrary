package com.broncolibrary.state;

import com.broncolibrary.model.Book;

public final class AvailableState implements BookState {
    @Override public void borrow(Book book) { book.setState(new BorrowedState()); }
    @Override public void returnBook(Book book, boolean hasReservations) { throw new IllegalStateException("Book is not borrowed."); }
    @Override public void releaseReservation(Book book) { throw new IllegalStateException("Book is not reserved."); }
    @Override public boolean canBorrow(boolean hasReadyReservation) { return true; }
    @Override public BookStatus getBookStatus() { return BookStatus.AVAILABLE; }
}
