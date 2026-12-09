# Post-generation refactoring

## Student's actual request

> Refactor BroncoLibrary by applying Clean Code and SOLID principles. Focus on extracting long methods, replacing magic strings with enums, improving encapsulation, and using polymorphism where appropriate.
> 
> Preserve the existing functionality and eight design patterns. Commit each refactoring separately to the implementation branch, verify that all existing tests continue to pass, and document the before-and-after changes in REFACTORING.md. Update the affected UML diagrams. Do not merge into main yet.

## Baseline and verified changes

Each linked GitHub Actions run completed successfully using Maven clean verify. The initial generated program is the baseline; the student also reported completing manual acceptance testing.

| Version | Commit | CI |
|---|---|---|
| Baseline | [c4ee2c7](https://github.com/Hugo-Mathus/BroncoLibrary/commit/c4ee2c7) | [Success](https://github.com/Hugo-Mathus/BroncoLibrary/actions/runs/48250262379) |
| Extract Method | [fcffd98](https://github.com/Hugo-Mathus/BroncoLibrary/commit/fcffd98) | [Success](https://github.com/Hugo-Mathus/BroncoLibrary/actions/runs/48261767723) |
| Enum | [740bb96](https://github.com/Hugo-Mathus/BroncoLibrary/commit/740bb96) | [Success](https://github.com/Hugo-Mathus/BroncoLibrary/actions/runs/48261864210) |
| Encapsulation | [4e77f3b](https://github.com/Hugo-Mathus/BroncoLibrary/commit/4e77f3b) | [Success](https://github.com/Hugo-Mathus/BroncoLibrary/actions/runs/48261959123) |
| Polymorphism | [e07d18a](https://github.com/Hugo-Mathus/BroncoLibrary/commit/e07d18a) | [Success](https://github.com/Hugo-Mathus/BroncoLibrary/actions/runs/48262030654) |

## Extract Method
Before: FileStorageAdapter.deserialize parsed, validated and rebuilt all four collections in one long method.
After: parseSnapshot, restoreBooks, restoreMembers, restoreLoans and restoreReservations are separate private methods called in the same order.
Reason: readability and separation of concerns; JSON schema, canonical references and error handling retained.

## Replace Magic Strings with Enum
Before: book.getState().getStatus().equals("AVAILABLE").
After: book.getState().getBookStatus() == BookStatus.AVAILABLE.
Reason: compile-time status checks and centralized constants. Default getStatus() still returns enum.name() to preserve JSON and console compatibility. Other persistence type tags remain strings.

## Improve Encapsulation
Before: getBooks() returned the mutable internal list; callers used getBooks().add(book).
After: getBooks() returns List.copyOf(books); addBook(Book) adds a non-null value. Equivalent changes apply to members, loans and reservations.
Reason: protect collection structure and clarify mutation; entities remain mutable and business validation remains in services. Added LibraryDataTest.

## Replace Conditional with Polymorphism
Before: ReservationService.canBorrow switched on BookStatus.
After: service computes whether the member has a READY reservation and delegates to book.getState().canBorrow(hasReadyReservation). AvailableState returns true, BorrowedState false, ReservedState returns the flag.
Reason: state-specific behavior belongs in concrete states. Added a unit test of all six eligibility combinations.

All original tests retained; two additional tests added. Eight patterns remain. Public Facade operations and JSON schema unchanged. Final manual retesting recommended. No merge into main. These are actual post-generation refactoring commits, not fabricated RED/GREEN history.
