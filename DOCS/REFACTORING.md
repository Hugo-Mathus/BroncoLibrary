# Refactoring notes

The original repository contained a minimal Book with an initial AvailableState and a no-argument Textbook. The implementation expands this into a validated Builder/Factory construction path and delegates operations to state objects. The original initial-state test now constructs a valid book through the builder.

Further design improvements introduced during implementation:

- Shared data injected through constructors instead of independent service collections.
- Facade uses a single change method for persistence and recovery instead of repeating save calls and recovery in every mutator.
- Reservation readiness is centralized in makeReady, used on return and cancellation, avoiding duplicate notification logic.
- JSON snapshot records store IDs, not duplicated domain graphs, preserving canonical references across restart.
- Archive removed books instead of deleting historical references.

These are design changes and proposed refactoring benefits. A separately executed before/after test comparison has not yet been established; verify with Maven before presenting them as tested refactorings. Original UML files are preserved; additional implementation details (Clock injection, archival, snapshot records, recovery) extend the initial design.
