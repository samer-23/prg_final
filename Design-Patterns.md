# Design Patterns Log — Smart Hospital Management System

Running log of the design patterns applied while building out `Model-Classes-Builder-Pattern.drawio`,
and the design problem each one solves. Update this file every time a new pattern is added to the diagram.

Per the project brief: minimum 1 Creational, 2 Structural, 2 Behavioral (5 total). A Singleton,
if used, does not count toward that minimum.

**Status: minimum met** — Builder (Creational, 1/1), Bridge + Facade (Structural, 2/2),
Strategy + State (Behavioral, 2/2).

---

## Creational

### Builder — `Patient`, `Doctor`, `Department`, `Appointment`

- **Problem:** these four entities each have several independent, partly-optional fields
  (e.g. `Patient`: name, phone, address, dateOfBirth, emergencyContact). A large multi-argument
  constructor is error-prone (easy to swap argument order) and doesn't fit flows where fields are
  collected incrementally (e.g. a receptionist filling in a patient form field by field, or an
  appointment being assembled from a separately-chosen patient and doctor).
- **Implementation:** each entity has a dedicated `XBuilder` class with fluent `withX(...)` methods
  that return the builder itself, ending in `build(): X`, which returns a fully-populated instance.
  `AppointmentBuilder` also depends on `Patient` and `Doctor` since an `Appointment` is built from
  both.
- **Where in the diagram:** `PatientBuilder`, `DoctorBuilder`, `DepartmentBuilder`,
  `AppointmentBuilder`, each connected to its product with a `<<creates>>` dependency.
- **Why Builder over plain setters:** setters allow a half-built, invalid object to exist and be
  passed around; Builder keeps construction and validation in one place (`build()`) and lets the
  product stay immutable once built — which maps onto the brief's "validate information and prevent
  invalid records" (§4.1) and "prevent appointments outside working hours" (§4.2) requirements.
- **Category status:** Creational — 1 pattern here. (The main project also has an `InvoiceFactory`
  Factory in the fuller class diagram, which is a separate Creational pattern there.)

---

## Structural

### Bridge — `User` ↔ `ResponsibilityChecker`

- **Problem:** which actions a logged-in user is allowed to perform (§3 "System Users" table:
  Administrator, Receptionist, Doctor, Pharmacist, Accountant each have a distinct responsibility
  set) needs to vary independently of the `User` role hierarchy itself. Putting the permission logic
  directly into `Administrator`/`Receptionist`/etc. via overriding would couple "what a user is" to
  "what checking an action looks like", and would force every future access-control change (e.g. a
  configurable/role-based policy instead of a hardcoded one) to touch the `User` subclasses.
- **Implementation:** `User` (the abstraction) holds a `responsibilityChecker: ResponsibilityChecker`
  field and exposes `hasAccess(action: String): boolean`, which delegates to
  `responsibilityChecker.hasAccess(action)` instead of implementing the check itself. 
  `ResponsibilityChecker` is the implementor `<<interface>>` with that one method.
  `AdministratorResponsibilityChecker`, `ReceptionistResponsibilityChecker`,
  `DoctorResponsibilityChecker`, `PharmacistResponsibilityChecker`, and
  `AccountantResponsibilityChecker` are the concrete implementors, each deciding yes/no for a given
  action based on that role's responsibility set from §3.
- **Where in the diagram:** `User` connects to `ResponsibilityChecker` with a composition
  (`<<bridge>>`) edge; the five `*ResponsibilityChecker` classes connect to `ResponsibilityChecker`
  with dashed realization edges. The existing `Administrator`/`Receptionist`/`Doctor`/`Pharmacist`/
  `Accountant` generalization edges into `User` are unchanged — they're the abstraction side (which
  *kind* of user this is); the checker hierarchy is the implementor side (*how* access is decided),
  and the two vary independently as Bridge intends.
- **Why Bridge over one `hasAccess` override per `User` subclass:** overriding ties the access logic
  to the account's class, so swapping or reconfiguring the permission rules for a role means editing
  `User`'s subclass. Routing through a `ResponsibilityChecker` reference means `hasAccess` behavior
  can be swapped per-instance (e.g. a custom policy for one admin account) without touching the
  `User` hierarchy, and the checkers can be tested in isolation from login/session concerns.
- **Category status:** Structural — 1 of 2 patterns here, still need 1 more.

### Facade — `Hospital` over the manager layer

- **Problem:** the functional requirements (§4.1–§4.8) span patient records, doctors/departments,
  appointments, the check-in queue, consultations, pharmacy/inventory, and billing — eight distinct
  subsystems. A GUI screen (or any other caller) that had to construct and coordinate
  `PatientManager`, `DoctorManager`, `AppointmentManager`, `QueueManager`, `ConsultationManager`,
  `PharmacyManager`, `BillingManager`, and `ReportManager` directly would need to know all eight
  APIs, plus re-implement the "is this user allowed to do this?" check (via `User.hasAccess`, the
  Bridge above) in every caller.
- **Implementation:** each subsystem got its own manager class holding the operations from its
  brief section:
  - `PatientManager` — `registerPatient`, `updatePatient`, `searchPatients`,
    `getPatientAppointments`, `deactivatePatient` (§4.1).
  - `DoctorManager` — `addDoctor`, `updateDoctor`, `deactivateDoctor`, `addDepartment`,
    `getDoctorSchedule` (§4.2).
  - `AppointmentManager` — `bookAppointment`, `rescheduleAppointment`, `cancelAppointment`,
    `getAvailableSlots`, `updateStatus` (§4.3).
  - `QueueManager` — `checkInPatient`, `assignToken`, `callNextPatient`, `markNoShow`,
    `getWaitingQueue` (§4.4).
  - `ConsultationManager` — `openMedicalFile`, `recordDiagnosis`, `requestTest`,
    `completeConsultation` (§4.5).
  - `PharmacyManager` — `getPendingPrescriptions`, `checkAvailability`, `dispenseMedication`,
    `updateInventory` (§4.6).
  - `BillingManager` — `generateInvoice`, `recordPayment`, `getBalance`, `getPaymentHistory` (§4.7).
  - `ReportManager` — `getDashboardSummary`, `getRevenueReport`, `getLowStockReport` (§4.8).

  `Hospital` is the facade: it holds a composed reference to all eight managers and exposes one
  simplified entry point per use case (e.g. `bookAppointment(user, patientId, doctorId, dateTime)`),
  taking the acting `User` as the first parameter and checking `user.hasAccess("<ACTION>")` (via the
  Bridge's `ResponsibilityChecker`) before delegating to the matching manager. A caller — a GUI
  controller, in the real app — only ever talks to `Hospital`, never to the eight managers directly.
- **Where in the diagram:** `Hospital` (`<<Facade>>`) has a composition edge to each of the eight
  `*Manager` classes, and a dependency on `User` for the access check. The managers keep their own
  dependencies on the domain entities they operate on: `PatientManager`→`Patient`,
  `DoctorManager`→`Doctor`/`Department`, `AppointmentManager`→`Appointment`/`Patient`/`Doctor`,
  `QueueManager`→`Appointment`, `ConsultationManager`→`Appointment`/`Patient`,
  `PharmacyManager`→`Prescription`/`Medication`, `BillingManager`→`Invoice`, and
  `ReportManager`→`Medication`/`Invoice` (low-stock and revenue reporting). `Prescription`,
  `Medication`, `Invoice`, `InvoiceItem`, and `Payment` are now modeled as entity classes (with
  `PrescriptionStatus` and `InvoiceState` enumerations, mirroring `AppointmentStatus`), so the
  `PharmacyManager`/`BillingManager`/`ReportManager` methods return those real types instead of
  `String`/`double` placeholders.
- **Why Facade over calling the managers directly:** Facade doesn't add new capability — the
  managers could be called directly — it collapses eight APIs plus a cross-cutting access check into
  one class with one call per use case, which is what §9 of the brief asks for ("business logic
  should not depend on a particular GUI screen") and keeps the role-based access rule
  (`user.hasAccess(...)`) enforced in exactly one place instead of once per GUI screen.
- **Category status:** Structural — 2 of 2 patterns here. Structural minimum met.

## Behavioral

### Strategy — `PaymentMethod` for `Payment`

- **Problem:** `BillingManager.recordPayment` needs to handle cash, card, and insurance payments, each
  with a different way of actually processing the amount (insurance needs a claim/approval step a
  cash payment doesn't, a card payment needs a different confirmation than cash). Hard-coding an
  if/else on a `method: String` field inside `BillingManager` or `Payment` means every time a new
  payment method is supported, existing code has to be edited and re-tested, and the branching logic
  lives apart from the data that describes each method — which is exactly what the brief's §4.7
  "record payments (cash, card, insurance)" wording calls for as distinct behaviors, not just distinct
  labels.
- **Implementation:** `PaymentMethod` is the strategy `<<interface>>` with one method,
  `pay(amount: Money): boolean`. `CashPayment`, `CardPayment`, and `InsurancePayment` are the concrete
  strategies, each implementing that one method in whatever way is specific to that payment channel.
  `Payment` (the context) holds a `method: PaymentMethod` field instead of the old `method: String`,
  so a `Payment` record carries a live, swappable strategy object rather than a label that something
  else has to branch on. `BillingManager.recordPayment` and `Hospital.processPayment` both gained a
  `method: PaymentMethod` parameter, so the caller picks the strategy and `BillingManager` just calls
  `method.pay(amount)` instead of switching on a string.
- **Where in the diagram:** `Payment` connects to `PaymentMethod` with a composition (`<<strategy>>`)
  edge; `CashPayment`/`CardPayment`/`InsurancePayment` connect to `PaymentMethod` with dashed
  realization edges; `BillingManager` has a dependency on `PaymentMethod` since it now takes one as a
  parameter.
- **Why Strategy over a `method: String` + if/else:** the if/else version means `BillingManager` has
  to know about every payment channel and be edited whenever one is added or changed; Strategy moves
  each channel's behavior into its own class, so adding e.g. a `MobileWalletPayment` later is a new
  class, not a changed one — and each payment method can be tested in isolation.
- **Category status:** Behavioral — 1 of 2 patterns here, still need 1 more.

### State — `AppointmentState` for `Appointment`

- **Problem:** an `Appointment` moves through `BOOKED → CHECKED_IN → IN_PROGRESS → COMPLETED`, or off
  to `CANCELLED`/`NO_SHOW`, and not every transition is legal from every status (e.g. a `COMPLETED`
  appointment can't be checked in, a `CANCELLED` one can't be marked as in-progress). With `status`
  as a plain `AppointmentStatus` enum field, that validation would have to live in whichever manager
  method changes it (`AppointmentManager.updateStatus`, `QueueManager.checkInPatient`,
  `ConsultationManager.completeConsultation`, ...), so the same "is this transition allowed" rule ends
  up duplicated across every caller instead of owned by the appointment's current status itself.
- **Implementation:** `AppointmentState` is the state `<<interface>>` with one method,
  `transitionTo(appointment: Appointment, target: AppointmentStatus): void`. `BookedState`,
  `CheckedInState`, `InProgressState`, `CompletedState`, `CancelledState`, and `NoShowState` are the
  concrete states — one per `AppointmentStatus` enum value — each deciding which `target` values are
  legal from that state and updating `appointment`'s current state object when a transition is valid
  (otherwise rejecting it). `Appointment` (the context) now holds `state: AppointmentState` instead of
  `status: AppointmentStatus` directly; the `AppointmentStatus` enum itself is unchanged and still
  used everywhere a plain status value is needed (manager method parameters, reports, etc.) — it's now
  the *target* type a transition is requested with, and the thing each concrete state corresponds to,
  rather than the field holding the current status.
- **Where in the diagram:** `Appointment` connects to `AppointmentState` with a composition
  (`<<state>>`) edge; the six concrete state classes connect to `AppointmentState` with dashed
  realization edges; `AppointmentState` keeps the existing dependency on `AppointmentStatus` (moved
  from the old direct `Appointment`→`AppointmentStatus` edge, since the enum is now consumed through
  the state interface's method signature instead of as `Appointment`'s own field type).
- **Why State over a plain enum field:** the enum only stores *which* status an appointment is in; it
  doesn't stop an invalid transition from being set, so that check would have to be re-implemented in
  every manager method that changes status. State attaches the "which transitions are legal from here"
  rule to the status itself, in one place per status, instead of once per caller.
- **Category status:** Behavioral — 2 of 2 patterns here. Behavioral minimum met.

---

## Other OOP design decisions (not counted as GoF patterns)

### `User` generalization hierarchy

- **What:** an abstract `User` base class (`userId`, `username`, `passwordHash`, `active`) with
  `Administrator`, `Receptionist`, `Pharmacist`, `Accountant` as empty role subclasses, and the
  existing `Doctor` entity also made a subclass of `User` (its own duplicate `active` field was
  removed since it's now inherited).
- **Why it's not listed as a pattern:** this is plain OOP inheritance modeling the "System Users"
  table (§3 of the brief: Administrator, Receptionist, Doctor, Pharmacist, Accountant), not a GoF
  design pattern — it belongs in the report's "OOP concepts demonstrated" section, not "Design
  patterns used."
- **Why `Doctor` extends `User` instead of a separate `DoctorAccount` class:** a doctor's login
  account and their clinical profile (specialty, consultationFee, department) are the same person/
  record in this system, so reusing the existing `Doctor` entity avoids a duplicate class and gives
  a single, short generalization edge instead of an extra association hop.
