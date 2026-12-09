# AI-assisted development record — BroncoLibrary

The first three prompts below are consolidated, retrospective specifications of the instructions and design decisions developed across the original conversation, not verbatim historical messages. Prompt 4 is the actual post-generation request. The course assignment, CS_2026_Final.docx, requires a single-deployable monolith, at least seven justified design patterns, unit and acceptance tests, architecture and UML documentation, and post-generation refactoring. The library-specific requirements below are our project design, not requirements prescribed by the instructor.

## Prompt 1 — Project context, requirements, architecture and UML

I am developing BroncoLibrary for Part 1 of my CS 3560 final project. I want a complete, console-based library management application that runs locally as a single Java monolith. Use Java 22, Maven and JUnit 5. The purpose is to manage physical books, members, loans and reservations while demonstrating object-oriented design and maintainable code.

### Functional requirements and use cases

- Library members must be able to view the catalog, search by title, author or ISBN, borrow and return books, reserve unavailable copies, cancel reservations, and view their borrowing history and notifications.
- Librarians must be able to add and remove books, register student and faculty members, and view active loans, reservations and members. Menu roles are organizational, not authenticated accounts.
- Support textbooks, novels and magazines. Each physical copy has a unique book ID; multiple copies may share an ISBN.
- Store book ID, ISBN, title, author, publisher and publication year. The first four fields are mandatory.
- Students may borrow up to five books for 14 days, with a $0.50 daily overdue fine. Faculty may borrow up to ten books for 30 days, with a $0.25 daily fine. These are fictional project policies.
- Record borrowing and due dates, return dates and the fine rate applicable when a loan begins. Calculate fines only for days overdue; no payment processing is required.
- A book begins AVAILABLE, becomes BORROWED when checked out, and becomes RESERVED upon return if a waiting reservation exists. Otherwise it becomes AVAILABLE.
- Use FIFO reservation ordering. Reject duplicate active reservations and reservations by the current borrower for the same copy. Do not allow a member to reserve an available copy. Only the READY reservation holder may collect a reserved copy, subject to the borrowing limit.
- When a book is returned, notify only the next waiting member. A cancelled ready reservation promotes the next member or releases the book if the queue is empty. Fulfill reservations when collected. No automatic expiration is required.
- Do not remove books with active loans or reservations. Preserve historical borrowing information.
- Persist books, members, loans, reservations and notifications in a local JSON file and restore them when the application restarts. Report invalid input and storage errors without silently discarding data.

### Architecture

Use a layered monolithic architecture with one executable JAR and one JVM. All components communicate through Java method calls, not REST or network messaging. Do not introduce a server, external database or message broker for this part.

Organize the code under com.broncolibrary:
- Presentation: Main and LibraryMenu.
- Application: LibraryFacade, CatalogService, MemberService, LoanService and ReservationService.
- Domain: Book and its concrete types, Member, Loan, Reservation and ReservationStatus.
- Shared application data: one LibraryData instance supplied to the services.
- Persistence: LibraryRepository, FileStorageAdapter and FileStorage, using library-data.json.
- Supporting packages: builder, factory, config, strategy, observer and state.

Use constructor injection where appropriate. Keep business rules outside the console and JSON details outside domain classes.

### UML design

Use the 17 PlantUML sources in DOCS as the design reference. They consist of:
- USE_CASES.puml, Domain_class_diagram.puml and Application_Services.puml.
- Factory_Method.puml, Builder.puml, Singleton.puml, Facade.puml, Adapter.puml, Strategy.puml, Observer.puml and State.puml.
- Borrowing_Book_Sequence_Diagram.puml, Reserve_Book_Sequence.puml and Return_Book_Sequence.puml.
- Book_State_Diagram.puml, Activity DIagram.puml and Component_Diagram.puml.

The diagrams define actors, classes, attributes, operations, relationships, state transitions, request flows and component dependencies. Follow them as the architectural contract; document any implementation-driven changes and synchronize the diagrams afterward. Do not treat the logical components as separately deployed services.

## Prompt 2 — My design pattern selection and justification

For BroncoLibrary, I want to use eight design patterns: three creational, two structural and three behavioral. I chose these because each addresses a specific requirement rather than adding patterns merely to satisfy the assignment.

### Creational patterns

1. **Factory Method:** Use an abstract BookFactory with createBook(BookBuilder), and concrete TextbookFactory, NovelFactory and MagazineFactory. I chose this to encapsulate creation of different Book subclasses, keep callers independent of concrete constructors and make it easier to introduce new book categories.
2. **Builder:** Use a fluent BookBuilder to collect required and optional metadata, validate it and delegate construction to the selected BookFactory. I chose this because books contain several attributes, some optional, and a long constructor would be harder to read and validate.
3. **Singleton:** Use an immutable LibraryConfiguration with a private constructor and one shared instance for student/faculty borrowing limits, loan periods and fine rates. I chose this to keep the fixed library policies consistent and avoid duplicating configuration values. Do not make LibraryData a singleton.

### Structural patterns

4. **Facade:** Use LibraryFacade as the console's unified entry point for catalog, member, loan and reservation operations. It should resolve IDs, coordinate the appropriate services and persist successful changes. I chose this to simplify the user interface and prevent it from depending directly on the internal service structure.
5. **Adapter:** Define LibraryRepository with save(LibraryData) and load(), implemented by FileStorageAdapter, which adapts FileStorage's text-based operations to the application's domain objects. I chose this to isolate JSON conversion and filesystem details from the business logic and allow alternative storage implementations without rewriting the services.

### Behavioral patterns

6. **Strategy:** Define BorrowingStrategy with methods for borrowing limit, loan duration and daily fine rate. Implement StudentBorrowingStrategy and FacultyBorrowingStrategy, selected for each Member. I chose this because the same borrowing workflow must apply different policies without embedding membership-type conditionals throughout the loan service.
7. **Observer:** Define BookObserver, implemented by Member, and ReservationNotifier to maintain subscriptions by book ID. ReservationService decides which waiting reservation becomes READY and the notifier delivers a targeted update. I chose this to decouple reservation processing from notification delivery and avoid notifying members who are not yet eligible to collect the book. Rebuild active subscriptions after loading persisted data.
8. **State:** Define BookState with AvailableState, BorrowedState and ReservedState. Book delegates borrowing, returning and releasing reservations to its current state; concrete states enforce valid transitions. I chose this because a book's permitted actions depend on its availability and I want to avoid placing all transition logic in one large conditional. Reservation eligibility and borrowing limits must still be checked by the appropriate services.

Implement these patterns in the specified packages and preserve their responsibilities. Explain how they collaborate during a borrow–reserve–return–collect scenario. Follow Clean Code and SOLID principles without adding unnecessary abstraction.

## Prompt 3 — Implementation and testing

Using the project specification and eight pattern decisions above, implement the remaining BroncoLibrary code in the existing Maven repository (Hugo-Mathus/BroncoLibrary). Preserve the existing UML work and initial BookState test. Work on a separate implementation branch and do not merge into main.

Implement the domain, services, JSON repository, facade and interactive console. Add unit tests for pattern behavior, validation, fine calculations and state transitions, plus acceptance tests for complete workflows, limits, FIFO reservations, notifications, persistence across restarts and invalid data. Provide build and execution instructions and verify with Maven. Use descriptive Git commits. The initial BookState exercise used TDD; subsequent grouped implementation commits should not be described as independently verified RED/GREEN cycles.

## Prompt 4 — Actual post-generation refactoring request (verbatim)

> Refactor BroncoLibrary by applying Clean Code and SOLID principles. Focus on extracting long methods, replacing magic strings with enums, improving encapsulation, and using polymorphism where appropriate.
>
> Preserve the existing functionality and eight design patterns. Commit each refactoring separately to the implementation branch, verify that all existing tests continue to pass, and document the before-and-after changes in REFACTORING.md. Update the affected UML diagrams. Do not merge into main yet.

Response: four separate commits extracted restoration methods, introduced BookStatus while retaining string compatibility, protected shared collections and delegated borrowing eligibility to concrete states. All four Maven CI runs succeeded. See [REFACTORING.md](REFACTORING.md) for actual diffs, explanations and verification evidence.
