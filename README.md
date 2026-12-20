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
javac -Xlint:all -d $classes $sources
java -cp $classes hospital.HospitalApplication
```

The application creates and connects the managers, then uses `data/` for persisted records.
Data files are written when the corresponding manager saves a change.
You can pass a different data folder as the first argument:

```powershell
java -cp $classes hospital.HospitalApplication "D:\HospitalData"
```

This entry point starts the business layer only. The GUI has not been implemented yet.

## Run the standalone checks

Compile the source and test files together, then run:

```powershell
$classes = Join-Path $env:TEMP "hospital-classes"
New-Item -ItemType Directory -Force $classes | Out-Null
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac -Xlint:all -d $classes $sources
java -cp $classes hospital.persistence.ManagerPersistenceTest
java -cp $classes hospital.persistence.FileHandlerTest
java -cp $classes hospital.appointment.AppointmentStateTest
java -cp $classes hospital.manager.PharmacyManagerTest
java -cp $classes hospital.manager.CoreManagersTest
```

Tests that use temporary folders do not modify the project's `data/` directory.

## Data files

The `FileHandler` stores patients, doctors, departments, appointments, queue entries, consultation
records, prescriptions, medication inventory, invoices, and payments as encoded CSV files. The
application uses the same data folder for all managers so related records can be restored together.
