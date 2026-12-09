# Requirements and use cases

Actors: library member and librarian (menu groupings, not authenticated roles).

Functional requirements: register members; add/remove/search/list books; borrow and return; reserve unavailable books and cancel reservations; FIFO readiness notification; calculate overdue fines; view history, active loans, reservations and notifications; persist data across restarts; student/faculty policies.

Nonfunctional: one deployable Java application; eight patterns; separated responsibilities; console validation; unit and acceptance tests; local persistence.

| Use case | Actor | Preconditions | Main flow | Alternative |
|---|---|---|---|---|
| Add book | Librarian | Unique ID, valid metadata | Build via factory, add, save | Reject duplicate/invalid data |
| Remove book | Librarian | No active loan/reservation | Archive, save | Reject unavailable book |
| Register member | Librarian | Unique ID | Select policy, register, save | Reject duplicate |
| Search | Either | None | Search title/author/ISBN | Empty results |
| Borrow | Member | Valid IDs, eligible copy, below limit | Create loan, transition state, fulfill ready reservation, save | Reject; offer reservation if unavailable |
| Reserve | Member | Unavailable book, no existing active loan/reservation for same member | Enqueue WAITING, subscribe, save | Reject duplicate or available copy |
| Return | Member | Matching active loan | Calculate fine, close loan, transition, notify next, save | Reject wrong borrower |
| Cancel | Member | Active reservation | Cancel, unsubscribe, promote next or release copy, save | Reject missing reservation |
| View history/notifications | Member | Registered member | Retrieve matching records | Reject unknown ID |

A successful mutation persists the new state. A book ID identifies one copy; ISBN can repeat. Completed loan history is retained.
