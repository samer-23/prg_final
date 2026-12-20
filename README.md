# Smart Hospital Management System

Java implementation of the hospital system's business logic and file persistence.

## Requirements

- JDK 17 or newer
- PowerShell on Windows, or a terminal with `javac` and `java` on PATH

## Compile and start

From the project folder in PowerShell:

```powershell
$classes = Join-Path $env:TEMP "hospital-classes"
New-Item -ItemType Directory -Force $classes | Out-Null
$sources = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -Xlint:all -d $classes $sources
java -cp $classes hospital.HospitalApplication
```

The application creates and connects the managers. On Windows, its default data folder is
`%APPDATA%\SmartHospital\data`; data files are written when the corresponding manager saves a change.
You can pass a different data folder as the first argument:

```powershell
java -cp $classes hospital.HospitalApplication "D:\HospitalData"
```

This entry point opens the Swing login screen and then the role-based dashboard.

The current demonstration accounts are `admin / admin123`, `receptionist / receptionist123`,
`doctor / doctor123`, `pharmacist / pharmacist123`, and `accountant / accountant123`.
They are temporary demonstration accounts; user-account management and account persistence
have not been added yet.

## Run the standalone checks

Compile the source and test files together, then run:

```powershell
$classes = Join-Path $env:TEMP "hospital-classes"
New-Item -ItemType Directory -Force $classes | Out-Null
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -Xlint:all -d $classes $sources
java -cp $classes hospital.persistence.ManagerPersistenceTest
java -cp $classes hospital.persistence.FileHandlerTest
java -cp $classes hospital.appointment.AppointmentStateTest
java -cp $classes hospital.manager.PharmacyManagerTest
java -cp $classes hospital.manager.CoreManagersTest
java -cp $classes hospital.manager.ManagementActionsTest
```

Tests that use temporary folders do not modify the project's `data/` directory.

## Data files

The `FileHandler` stores patients, doctors, departments, appointments, queue entries, consultation
records, prescriptions, medication inventory, invoices, and payments as encoded CSV files. The
application uses the same data folder for all managers so related records can be restored together.

## Validation design

Domain and manager checks share `hospital.validation.ValidationRules`. Each rule is composed from
small handlers in `ValidationChain`, a Chain of Responsibility: handlers run in order and stop
immediately when one rejects the input. The rules cover names and IDs, contact numbers, required
text, dates, amounts and quantities, and appointment time slots. `ValidationChainTest` checks both
valid and invalid boundary cases.

Additional patterns are in `hospital.designpattern`: Factory Method creates payment strategies,
Observer lets the dashboard react to billing events, and Command wraps payment recording as an
executable operation. The billing screen uses all three in its payment flow.
