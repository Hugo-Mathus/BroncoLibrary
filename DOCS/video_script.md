# BroncoLibrary — Final Video Script

**CS 3560 | Part 1: Monolithic Application**

**Maximum duration:** 5 minutes. **Target:** 5 minutes (rehearse to finish slightly earlier).

## Recording schedule

| Time | Section |
|---|---|
| 0:00–0:30 | Introduction and requirements |
| 0:30–1:20 | Architecture and Component Diagram |
| 1:20–2:50 | Eight design patterns |
| 2:50–3:30 | Code execution flow |
| 3:30–4:10 | Refactoring and testing |
| 4:10–5:00 | Live demonstration and conclusion |

## 1. Introduction and requirements (0:00–0:30)

**Show:** README.md and Use Case Diagram.

Hello, my name is Hugo Mathus, and for Part 1 of my CS 3560 final project, I designed BroncoLibrary, a monolithic library management application developed in Java.

The application has two main actors: library members and librarians. Members can borrow, return, search for, and reserve books, while librarians manage the catalog and register members.

The system also supports different borrowing policies for students and faculty, overdue fines, reservation notifications, and persistent data storage.

## 2. Architecture and Component Diagram (0:30–1:20)

**Show:** Rendered Component Diagram, and briefly display AI_PROMPTS.md as evidence of the design instructions.

For BroncoLibrary, I selected a layered monolithic architecture, where all components execute within a single JVM and are packaged into one deployable JAR.

As shown in the component diagram, library members and librarians interact with the presentation layer through LibraryMenu.

The menu communicates with LibraryFacade, which acts as the entry point to the application layer and coordinates the catalog, member, loan, and reservation services.

These services operate on domain objects, such as books, members, loans, and reservations, and share a common LibraryData instance.

The persistence layer uses the LibraryRepository interface and FileStorageAdapter to convert domain objects into JSON through Gson and store them locally.

The diagram also shows how the design patterns support different components of the architecture.

I chose this architecture because it provides separation of concerns without introducing the complexity of distributed communication. All components communicate through local Java method calls.

### What to point at (not narration)

| Component | What to emphasize |
|---|---|
| Actors | Members and librarians interact with the same interface. |
| Presentation Layer | Main initializes the application; LibraryMenu handles interaction. |
| Application Layer | LibraryFacade coordinates the four business services. |
| Domain Layer | Represents the main business entities. |
| Shared Application Data | Services operate on the same LibraryData instance. |
| Persistence Layer | Repository, Adapter, Gson and JSON storage. |
| Design Patterns | Support object creation, policies, notifications and state management. |
| Outer boundary | All components belong to one deployable application. |

## 3. Eight design patterns (1:20–2:50)

**Show:** The corresponding Java classes while explaining each pattern.

For this application, I selected eight design patterns.

Starting with the creational patterns, I used **Factory Method** through BookFactory and its concrete factories to create different book categories without exposing their construction details.

I used **Builder** through BookBuilder to simplify the construction and validation of books with multiple attributes.

I selected **Singleton** through LibraryConfiguration to maintain one shared configuration containing borrowing limits, loan durations, and fine rates.

For the structural patterns, I used **Facade** through LibraryFacade to provide a unified interface between the console and the application services.

I selected **Adapter** through FileStorageAdapter to convert domain objects into JSON, separating business logic from file storage.

For the behavioral patterns, I used **Strategy** through BorrowingStrategy to implement different borrowing policies for students and faculty without duplicating the borrowing workflow.

I selected **Observer** through ReservationNotifier and BookObserver to notify members when their reserved books become available.

Finally, I used **State** through BookState and its three concrete implementations to encapsulate the behavior and transitions of available, borrowed, and reserved books.

Each pattern addresses a specific requirement while improving separation of responsibilities and maintainability.

### Code to display (not narration)

| Pattern | Class | Highlight |
|---|---|---|
| Factory Method | BookFactory | createBook() |
| Builder | BookBuilder | build() |
| Singleton | LibraryConfiguration | getInstance() |
| Facade | LibraryFacade | Service dependencies |
| Adapter | FileStorageAdapter | save() and load() |
| Strategy | BorrowingStrategy | Policy methods |
| Observer | ReservationNotifier | notifyObserver() |
| State | BookState | Concrete state implementations |

Do not read every method; show the relevant code while explaining its purpose.

## 4. Code execution flow (2:50–3:30)

**Show:** Borrow Book Sequence Diagram, LibraryFacade.java and LoanService.java.

To explain how the implementation works, consider the borrowing process.

LibraryMenu receives the member and book IDs and calls LibraryFacade. The Facade retrieves the corresponding objects and passes them to LoanService.

LoanService uses the member's Strategy to validate the borrowing limit, while ReservationService delegates borrowing eligibility to the current BookState.

If the request is valid, a loan is created, the book transitions to BorrowedState, and the Facade persists the updated data through the Adapter.

Finally, the console displays the borrowing confirmation and due date. This demonstrates how multiple design patterns collaborate within a single request.

## 5. Refactoring and testing (3:30–4:10)

**Show:** REFACTORING.md, GitHub commits and JUnit results.

After generating the initial implementation, I requested four refactorings.

First, I extracted the JSON deserialization logic into smaller methods to improve readability.

Second, I replaced hardcoded state strings with an enum to improve type safety.

Third, I improved encapsulation by returning unmodifiable collections from LibraryData.

Finally, I replaced a switch statement with polymorphism, delegating borrowing eligibility to the concrete book states.

These changes improve maintainability, Single Responsibility, and the Open/Closed Principle.

Each refactoring was committed separately and verified through automated testing. The final application contains ten unit tests and four acceptance tests, all of which passed.

### Before-and-after comparisons (not narration)

| Before | After |
|---|---|
| Long `deserialize()` method | Smaller restoration methods |
| `"AVAILABLE"` comparisons | `BookStatus.AVAILABLE` |
| `return books;` | `return List.copyOf(books);` |
| State switch statement | `state.canBorrow()` |

## 6. Live demonstration and conclusion (4:10–5:00)

**Show:** Running BroncoLibrary application.

Prepare two registered members and one available book before recording.

### Demonstration checklist (not narration)

- [ ] Option 3 — Hugo borrows B001 (student).
- [ ] Option 5 — Krystal reserves B001 (faculty).
- [ ] Option 4 — Hugo returns B001.
- [ ] Option 8 — Display Krystal's notification.
- [ ] Option 3 — Krystal collects B001.

### Narration

Now I will demonstrate the application.

First, a student borrows a book using a fourteen-day borrowing policy.

A faculty member then reserves the unavailable book.

When the student returns it, the book transitions to ReservedState, and the faculty member receives a notification through the Observer pattern.

The faculty member can now borrow the book using a thirty-day borrowing policy.

All changes are automatically persisted in a local JSON file.

In conclusion, BroncoLibrary demonstrates how eight design patterns, layered architecture, and Clean Code principles can be applied to a complete monolithic application. The source code, UML diagrams, AI prompts, tests, refactoring documentation, and setup instructions are available on GitHub.

This concludes Part 1 of my final project.

---

## Before recording

- [ ] GitHub README and AI prompts.
- [ ] Rendered UML diagrams.
- [ ] Java classes for the eight design patterns.
- [ ] LibraryFacade.java and LoanService.java.
- [ ] Refactoring documentation and successful test results.
- [ ] Running application with prepared demonstration data.

Timing is approximate. Rehearse with a stopwatch, especially the live demonstration. Avoid entering registration information during recording so that the video stays within the five-minute limit.
