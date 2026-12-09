package com.broncolibrary.ui;

import com.broncolibrary.builder.BookBuilder;
import com.broncolibrary.facade.LibraryFacade;
import com.broncolibrary.factory.*;
import com.broncolibrary.model.*;
import com.broncolibrary.strategy.*;
import java.util.*;

public final class LibraryMenu {
    private final LibraryFacade facade;
    private final Scanner input = new Scanner(System.in);

    public LibraryMenu(LibraryFacade facade) { this.facade = facade; }

    public void run() {
        System.out.println("Welcome to BroncoLibrary!");
        while (true) {
            System.out.println("""
                    
                    === BroncoLibrary ===
                    MEMBER
                    1. View catalog
                    2. Search books
                    3. Borrow book
                    4. Return book
                    5. Reserve book
                    6. Cancel reservation
                    7. Borrowing history
                    8. Notifications
                    LIBRARIAN
                    9. Add book
                    10. Remove book
                    11. Register member
                    12. View active loans
                    13. View reservations
                    14. View members
                    0. Exit
                    """);
            try {
                switch (ask("Choice")) {
                    case "0" -> { return; }
                    case "1" -> show(facade.getAllBooks());
                    case "2" -> show(facade.searchBooks(ask("Title, author or ISBN")));
                    case "3" -> borrow();
                    case "4" -> System.out.println("Returned. Fine: $" + facade.returnBook(ask("Member ID"), ask("Book ID")));
                    case "5" -> System.out.println("Reservation: " + facade.reserveBook(ask("Member ID"), ask("Book ID")));
                    case "6" -> { facade.cancelReservation(ask("Member ID"), ask("Book ID")); System.out.println("Cancelled."); }
                    case "7" -> show(facade.getBorrowingHistory(ask("Member ID")));
                    case "8" -> show(facade.getNotifications(ask("Member ID")));
                    case "9" -> addBook();
                    case "10" -> { facade.removeBook(ask("Book ID")); System.out.println("Removed."); }
                    case "11" -> register();
                    case "12" -> show(facade.getActiveLoans());
                    case "13" -> show(facade.getReservations());
                    case "14" -> facade.getAllMembers().forEach(m -> System.out.println(m.getId() + " | " + m.getName()));
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (NoSuchElementException e) { return; }
            catch (RuntimeException e) { System.out.println("Error: " + e.getMessage()); }
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().trim();
    }

    private void show(List<?> items) {
        if (items.isEmpty()) System.out.println("No results.");
        else items.forEach(System.out::println);
    }

    private void borrow() {
        String member = ask("Member ID"), book = ask("Book ID");
        try {
            Loan loan = facade.borrowBook(member, book);
            System.out.println("Borrowed. Due: " + loan.getDueDate());
        } catch (IllegalStateException e) {
            if (!"Book unavailable for this member.".equals(e.getMessage())) throw e;
            System.out.println(e.getMessage());
            if (ask("Reserve instead? (y/n)").equalsIgnoreCase("y"))
                System.out.println("Reservation: " + facade.reserveBook(member, book));
        }
    }

    private void addBook() {
        BookFactory factory = switch (ask("Type (1 Textbook, 2 Novel, 3 Magazine)")) {
            case "1" -> new TextbookFactory();
            case "2" -> new NovelFactory();
            case "3" -> new MagazineFactory();
            default -> throw new IllegalArgumentException("Invalid book type.");
        };
        BookBuilder builder = new BookBuilder().setId(ask("Book ID")).setIsbn(ask("ISBN"))
                .setTitle(ask("Title")).setAuthor(ask("Author")).setPublisher(ask("Publisher (optional)"));
        String year = ask("Publication year (optional)");
        if (!year.isBlank()) builder.setPublicationYear(Integer.parseInt(year));
        facade.addBook(builder.build(factory));
        System.out.println("Book added.");
    }

    private void register() {
        BorrowingStrategy strategy = switch (ask("Type (1 Student, 2 Faculty)")) {
            case "1" -> new StudentBorrowingStrategy();
            case "2" -> new FacultyBorrowingStrategy();
            default -> throw new IllegalArgumentException("Invalid membership type.");
        };
        facade.registerMember(new Member(ask("Member ID"), ask("Name"), ask("Email"), strategy));
        System.out.println("Member registered.");
    }
}
