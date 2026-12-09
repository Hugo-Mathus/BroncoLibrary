# AI-assisted development record

The following are representative prompts from the development conversation (not a complete transcript):

- "Let's build the monolithic library management system. Let's start Phase 1."
- "Ok first help me create the UML's for all the project, so we can start"
- "Lets go with the builder"
- "lets go with the singleton"
- "Lets go with the facade"
- "lets go with strategy"
- "Lets do the observer"
- "Lets work now on the State"
- "ok do all the steps to finish the program"
- "can I give you the github repo and you create the files and add the code of the project?"
- "Ok do the program and then we will se if we can merge it to the main branch."

AI assisted with the architecture, diagrams, implementation, tests and documentation. The original initial-state TDD exercise was performed by the student. Subsequent grouped commits include tests but do not constitute independently verified red/green cycles. Review and run all tests before submission.

## Actual post-generation refactoring request

> Refactor BroncoLibrary by applying Clean Code and SOLID principles. Focus on extracting long methods, replacing magic strings with enums, improving encapsulation, and using polymorphism where appropriate.
>
> Preserve the existing functionality and eight design patterns. Commit each refactoring separately to the implementation branch, verify that all existing tests continue to pass, and document the before-and-after changes in REFACTORING.md. Update the affected UML diagrams. Do not merge into main yet.

Response: four separate commits extracted restoration methods, introduced BookStatus while retaining string compatibility, protected shared collections, and delegated eligibility to concrete states. All four Maven CI runs succeeded. See REFACTORING.md for before-and-after comparisons and CI evidence.
