package com.broncolibrary.facade;

import com.broncolibrary.model.*;
import com.broncolibrary.observer.ReservationNotifier;
import com.broncolibrary.repository.LibraryRepository;
import com.broncolibrary.service.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.*;
import java.util.function.Supplier;

public final class LibraryFacade {
    private final LibraryRepository repository;
    private final Clock clock;
    private LibraryData libraryData;
    private CatalogService catalogService;
    private MemberService memberService;
    private LoanService loanService;
    private ReservationService reservationService;
    private boolean usable = true;

    public LibraryFacade(LibraryRepository repository) { this(repository, Clock.systemDefaultZone()); }
    public LibraryFacade(LibraryRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.clock = Objects.requireNonNull(clock);
        initialize(repository.load());
    }

    private void initialize(LibraryData data) {
        libraryData = data;
        catalogService = new CatalogService(data);
        memberService = new MemberService(data);
        reservationService = new ReservationService(data, new ReservationNotifier(), clock);
        loanService = new LoanService(data, reservationService, clock);
    }

    private void checkUsable() {
        if (!usable) throw new IllegalStateException("Storage recovery failed; restart the application.");
    }

    private void saveData() { repository.save(libraryData); }

    // All mutations use one persistence and recovery path.
    private <T> T change(Supplier<T> operation) {
        checkUsable();
        T result = operation.get();
        try { saveData(); }
        catch (RuntimeException failure) {
            try { initialize(repository.load()); }
            catch (RuntimeException recoveryFailure) {
                usable = false;
                failure.addSuppressed(recoveryFailure);
            }
            throw failure;
        }
        return result;
    }

    public void addBook(Book book) { change(() -> { catalogService.addBook(book); return null; }); }
    public void removeBook(String id) { change(() -> { catalogService.removeBook(id); return null; }); }
    public List<Book> searchBooks(String query) { checkUsable(); return catalogService.searchBooks(query); }
    public List<Book> getAllBooks() { checkUsable(); return catalogService.getAllBooks(); }
    public void registerMember(Member member) { change(() -> { memberService.registerMember(member); return null; }); }
    public List<Member> getAllMembers() { checkUsable(); return memberService.getAllMembers(); }

    public Loan borrowBook(String memberId, String bookId) {
        return change(() -> loanService.borrowBook(memberService.findMember(memberId), catalogService.findBook(bookId)));
    }

    public BigDecimal returnBook(String memberId, String bookId) {
        return change(() -> loanService.returnBook(memberService.findMember(memberId), catalogService.findBook(bookId)));
    }

    public List<Loan> getActiveLoans() { checkUsable(); return loanService.getActiveLoans(); }
    public List<Loan> getBorrowingHistory(String memberId) {
        checkUsable();
        memberService.findMember(memberId);
        return loanService.getBorrowingHistory(memberId);
    }

    public Reservation reserveBook(String memberId, String bookId) {
        return change(() -> reservationService.reserveBook(memberService.findMember(memberId), catalogService.findBook(bookId)));
    }

    public void cancelReservation(String memberId, String bookId) {
        change(() -> { reservationService.cancelReservation(memberService.findMember(memberId),
                catalogService.findBook(bookId)); return null; });
    }

    public List<Reservation> getReservations() { checkUsable(); return reservationService.getReservations(); }
    public List<String> getNotifications(String memberId) {
        checkUsable();
        return memberService.findMember(memberId).getNotifications();
    }
}
