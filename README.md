# Smart Hospital Appointment Management System

A console-based Java application developed using Core Java for the Smart Hospital Appointment Management System assessment.

## Requirements
- JDK 21 or newer
- IntelliJ IDEA, Eclipse, or terminal
- Git

## Run the project

### IntelliJ IDEA
1. Open this folder as a project.
2. Open `src/Main.java`.
3. Make sure the project SDK is JDK 21 or newer.
4. Run `Main`.

### Terminal
From the project folder:

```bash
javac -d out src/Main.java
java -cp out Main
```

## Features

### Module 1: Doctor & Patient Management
- Display all predefined doctors.
- Search doctors by specialization.
- Search patients by patient ID.
- Filter doctors with consultation fees above Rs. 600.
- Sort doctors by consultation fee.
- Uses `List.of()`, `Map.of()`, records, lambdas, functional interfaces, method references, and Stream API.

### Module 2: Appointment Booking & Management
- Book an appointment using patient ID and doctor ID.
- Automatically use the selected doctor's consultation fee.
- Search appointments by ID.
- Display and cancel appointments.
- Display today's appointments.
- Prevent duplicate bookings for the same doctor, date, and time.
- Uses `Optional`, `LocalDate`, `LocalTime`, records, switch expressions, a sealed interface, and pattern matching.

### Module 3: Hospital Analytics & Async Report
- Count total, booked, and cancelled appointments.
- Calculate revenue from booked appointments.
- Group appointments by doctor and identify the busiest doctor.
- Generate an asynchronous report using two tasks.
- Uses Stream API, Collectors, `Callable`, `Future`, `ExecutorService`, `CompletableFuture`, `thenApply()`, and `thenAccept()`.

## Sample patient data
The assessment specifies doctor data but does not provide a patient dataset. This project includes five sample patients (IDs 201–205) so that search and booking can be tested. Update the `patients` map in `Main.java` if your instructor provides different patient records.

## Notes
- Data is stored in memory. It resets when the application is restarted.
- Appointment IDs begin at 5001.
- Dates are entered as `yyyy-MM-dd` and times as `HH:mm`.
