# PDF Requirements Review

Reviewed against `Prog-II-Final_Project-Fall2026.pdf`. This review records the current code state, including the first Swing GUI pass.

## Completed or substantially present

- Java domain and manager packages are separated. `Hospital` is a facade over the main operations.
- Patient registration, update, search, deactivation, and appointment lookup are present.
- Doctor add/update/deactivation and department addition are present.
- Appointment booking, rescheduling, cancellation, available slots, overlap checks, working-hour checks, and State Pattern transitions are present.
- Queue check-in, priority ordering, call-next, and no-response handling are present.
- Consultation history, symptoms, vitals, diagnosis, notes, requested tests, prescriptions, and completion are present.
- Pharmacy stock checks, low-stock report, partial dispensing, and quantity checks are present.
- Patient, doctor, and department names accept Unicode letters and common name punctuation, while rejecting blank values and digits. Patient/doctor reactivation, safe department deletion, and safe medication removal are available.
- Shared validation uses a Chain of Responsibility in `hospital.validation.ValidationChain` and `ValidationRules`; domain objects and appointment booking apply it to identifiers, names, phone numbers, quantities, money, dates, and business-hour slots.
- `hospital.designpattern` contains Factory Method creators for payment types, a billing Observer publisher used by the dashboard, and a `RecordPaymentCommand` invoked by the billing screen.
- Invoice item/discount data model, partial/full payments, balances, history, and revenue reports are present.
- Managers persist and restore their data through `FileHandler`. Standalone tests cover persistence and manager edge cases.
- `HospitalApplication` wires the managers to one data directory and provides a Java entry point.
- Swing login, role-filtered navigation, a metric dashboard, and module screens for patients, doctors, departments, appointments, queue, consultations, pharmacy, billing, and reports are present in `hospital.gui`.

## Still missing or incomplete

- **Patient requirements:** patient IDs are supplied by callers instead of generated; no invoice lookup by patient is exposed.
- **Doctor and department requirements:** no per-doctor working schedule; department update/deactivation are absent. Office hours are fixed globally at 09:00–17:00.
- **Billing requirements:** `BillingManager` generates only a consultation-fee invoice. It has no operation to generate invoices for medication/additional services or apply a discount through the manager.
- **Pharmacy requirements:** no manager operation to reject a prescription. Dispensing is tracked as a quantity but the system does not keep a separate dated dispensing history.
- **Dashboard requirements:** current summary has counts/revenue/low stock, but no recent activity, doctor schedules, or date/filter selection.
- **GUI requirements:** the current login uses temporary built-in demonstration accounts. There is no account manager or persistence for users. Calendar views, charts, recent activity, and fuller inline feedback/confirmation flows remain to be added.
- **Pattern minimum:** Builder, Facade, State, and Strategy are represented. The PDF requires two structural patterns; only Facade is clearly implemented as one, so a second structural pattern is still needed.
- **UML deliverables:** the workspace currently contains one draw.io file. The PDF also asks for use case, two sequence, activity, and state diagrams; these were not found as separate diagrams in the workspace. The class diagram should be rechecked against the current code.
- **Testing and failures:** current standalone checks pass, but tests do not yet exercise authorization scenarios or simulated read/write failures. Persistence writes are atomic per file, not transactional across multiple files.
- **Report deliverable:** a Word report file is present in the workspace, but its completeness has not been reviewed. The PDF requires design-pattern and SOLID explanations, testing results, challenges, GUI screenshots, and team contributions.

## Checks run for this review

- Compiled all source and test Java files with `javac -Xlint:all`.
- Ran `ManagerPersistenceTest`, `FileHandlerTest`, `AppointmentStateTest`, `PharmacyManagerTest`, and `CoreManagersTest`; all passed.
- Ran `ManagementActionsTest` for name validation, patient/doctor reactivation, and guarded department/medication deletion; it passed.
- Ran `ValidationChainTest` for handler ordering, name/ID formats, phone and date boundaries, and appointment-slot edges; it passed.
- Ran `DesignPatternTest` for payment factory selection, billing event notifications, and command execution; it passed.
- Started `HospitalApplication` with a temporary data directory to verify the composition root.
- Compiled the Swing GUI with `javac -Xlint:all`; inspected the login, dashboard, patient, and doctor screens in the running app.
