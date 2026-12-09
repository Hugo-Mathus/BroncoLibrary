package com.broncolibrary.state;

import com.broncolibrary.model.Book;

public final class ReservedState implements BookState {
    @Override public void borrow(Book book) { book.setState(new BorrowedState()); }
    @Override public void returnBook(Book book, boolean hasReservations) { throw new IllegalStateException("Book is not borrowed."); }
    @Override public void releaseReservation(Book book) { book.setState(new AvailableState()); }
    @Override public boolean canBorrow(boolean hasReadyReservation) { return hasReadyReservation; }
    @Override public BookStatus getBookStatus() { return BookStatus.RESERVED; }
}
