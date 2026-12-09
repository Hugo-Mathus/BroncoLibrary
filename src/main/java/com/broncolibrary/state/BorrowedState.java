package com.broncolibrary.state;

import com.broncolibrary.model.Book;

public final class BorrowedState implements BookState {
    @Override public void borrow(Book book) { throw new IllegalStateException("Book is already borrowed."); }
    @Override public void returnBook(Book book, boolean hasReservations) { book.setState(hasReservations ? new ReservedState() : new AvailableState()); }
    @Override public void releaseReservation(Book book) { throw new IllegalStateException("Book is borrowed."); }
    @Override public boolean canBorrow(boolean hasReadyReservation) { return false; }
    @Override public BookStatus getBookStatus() { return BookStatus.BORROWED; }
}
