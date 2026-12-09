# BroncoLibrary

CS 3560 Final Project — Part 1. A Java layered monolithic library management application with eight GoF-style design patterns.

## Setup

Install JDK 22 and Maven. From the repository root:

```sh
mvn clean verify
java -jar target/BroncoLibrary-1.0-SNAPSHOT.jar
```

Alternatively run com.broncolibrary.Main in IntelliJ. The optional first command-line argument selects a JSON data file. By default data is saved to library-data.json, ignored by Git. Start with an empty file path (not an empty existing file).

## Demonstration

Register two students (option 11), add a textbook (9), borrow it as the first student (3), reserve it as the second (5), return as the first (4), view notifications for the second (8), then collect it as the second (3). Restart to demonstrate persistence. Use option 7 to view borrowing history.

## Architecture

One JAR, one JVM, direct Java calls. Main initializes the repository and facade; the facade injects shared LibraryData into services. Services enforce domain rules; the adapter stores versioned JSON snapshots with references by ID. No server or broker is needed.

## Patterns

| Pattern | Classes | Purpose |
|---|---|---|
| Factory Method | BookFactory, TextbookFactory, NovelFactory, MagazineFactory | Create concrete book types |
| Builder | BookBuilder | Assemble and validate book metadata |
| Singleton | LibraryConfiguration | Immutable shared policy configuration |
| Strategy | BorrowingStrategy, StudentBorrowingStrategy, FacultyBorrowingStrategy | Select member policies |
| State | BookState, AvailableState, BorrowedState, ReservedState | Delegate availability transitions |
| Observer | BookObserver, Member, ReservationNotifier | Notify eligible reservation holders |
| Adapter | LibraryRepository, FileStorageAdapter, FileStorage | Adapt string storage to domain data |
| Facade | LibraryFacade | Coordinate services and persistence |

## Documentation

See DOCS for UML, requirements, use cases, AI prompt record and refactoring notes.

## Scope and limitations

Student: 5 books, 14 days, $0.50/day. Faculty: 10 books, 30 days, $0.25/day. Policies are fictional. Notifications are in-app. No login, real payments, expiration, or concurrent processes. Removed books are archived to preserve historical references. Do not edit the JSON manually. Tests must pass before merging; this README does not certify execution.
