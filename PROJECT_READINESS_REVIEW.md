# PDF Requirements Review

Reviewed against `Prog-II-Final_Project-Fall2026.pdf`. This review records the current code state; it does not count the deferred GUI as implemented.

## Completed or substantially present

- Java domain and manager packages are separated. `Hospital` is a facade over the main operations.
- Patient registration, update, search, deactivation, and appointment lookup are present.
- Doctor add/update/deactivation and department addition are present.
- Appointment booking, rescheduling, cancellation, available slots, overlap checks, working-hour checks, and State Pattern transitions are present.
- Queue check-in, priority ordering, call-next, and no-response handling are present.
- Consultation history, symptoms, vitals, diagnosis, notes, requested tests, prescriptions, and completion are present.
- Pharmacy stock checks, low-stock report, partial dispensing, and quantity checks are present.
- Invoice item/discount data model, partial/full payments, balances, history, and revenue reports are present.
- Managers persist and restore their data through `FileHandler`. Standalone tests cover persistence and manager edge cases.
- `HospitalApplication` wires the managers to one data directory and provides a Java entry point.

## Still missing or incomplete

- **Patient requirements:** patient IDs are supplied by callers instead of generated; no invoice lookup by patient is exposed.
- **Doctor and department requirements:** no per-doctor working schedule; department update/deactivation are absent. Office hours are fixed globally at 09:00–17:00.
- **Billing requirements:** `BillingManager` generates only a consultation-fee invoice. It has no operation to generate invoices for medication/additional services or apply a discount through the manager.
- **Pharmacy requirements:** no manager operation to reject a prescription. Dispensing is tracked as a quantity but the system does not keep a separate dated dispensing history.
- **Dashboard requirements:** current summary has counts/revenue/low stock, but no recent activity, doctor schedules, or date/filter selection.
- **Pattern minimum:** Builder, Facade, State, and Strategy are represented. The PDF requires two structural patterns; only Facade is clearly implemented as one, so a second structural pattern is still needed.
- **UML deliverables:** the workspace currently contains one draw.io file. The PDF also asks for use case, two sequence, activity, and state diagrams; these were not found as separate diagrams in the workspace. The class diagram should be rechecked against the current code.
- **Testing and failures:** current standalone checks pass, but tests do not yet exercise authorization scenarios or simulated read/write failures. Persistence writes are atomic per file, not transactional across multiple files.
- **Report deliverable:** no project report was found. The PDF requires design-pattern and SOLID explanations, testing results, challenges, GUI screenshots, and team contributions.

## Deferred by request

- The complete GUI, login screen, role-based navigation, module screens, charts, calendar, and user feedback remain unimplemented for now.

## Checks run for this review

- Compiled all source and test Java files with `javac -Xlint:all`.
- Ran `ManagerPersistenceTest`, `FileHandlerTest`, `AppointmentStateTest`, `PharmacyManagerTest`, and `CoreManagersTest`; all passed.
- Started `HospitalApplication` with a temporary data directory to verify the composition root.
