import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.Collectors;

public class Main {

    record Doctor(int id, String name, String specialization, double fee) {}

    record Patient(int id, String name, int age, String phone) {}

    enum Status { BOOKED, CANCELLED, SCHEDULED_LATER }

    record Appointment(
            int id,
            Patient patient,
            Doctor doctor,
            LocalDate date,
            LocalTime time,
            double fee,
            Status status
    ) {
        Appointment withStatus(Status newStatus) {
            return new Appointment(id, patient, doctor, date, time, fee, newStatus);
        }
    }

    sealed interface BookingResult permits BookingSuccess, BookingFailure {}

    record BookingSuccess(Appointment appointment) implements BookingResult {}

    record BookingFailure(String message) implements BookingResult {}

    private static final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

    // Required predefined data using List.of() and Map.of().
    private static final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    // The assessment gives doctor records but does not specify patient seed data.
    // These sample patients make patient search and booking immediately testable.
    private static final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul", 22, "9876543210"),
            202, new Patient(202, "Ananya", 24, "9876543211"),
            203, new Patient(203, "Rohit", 28, "9876543212"),
            204, new Patient(204, "Sneha", 21, "9876543213"),
            205, new Patient(205, "Aarav", 30, "9876543214")
    );

    private static final Map<Integer, Appointment> appointments = new LinkedHashMap<>();
    private static int nextAppointmentId = 5001;

    public static void main(String[] args) {
        System.out.println("""

                =====================================
                   HOSPITAL APPOINTMENT MANAGEMENT
                =====================================
                """);

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter your choice from the above given options: ");

            // Switch expression
            String message = switch (choice) {
                case 1 -> { displayDoctors(); yield "Doctors displayed."; }
                case 2 -> { searchDoctorBySpecialization(); yield "Search completed."; }
                case 3 -> { searchPatientById(); yield "Search completed."; }
                case 4 -> { bookAppointment(); yield "Booking operation completed."; }
                case 5 -> { displayAllAppointments(); yield "Appointments displayed."; }
                case 6 -> { searchAppointmentById(); yield "Search completed."; }
                case 7 -> { cancelAppointment(); yield "Cancellation operation completed."; }
                case 8 -> { displayTodaysAppointments(); yield "Today's appointments displayed."; }
                case 9 -> { generateHospitalReport(); yield "Report generated."; }
                case 10 -> { generateAsyncReport(); yield "Async report completed."; }
                case 11 -> { running = false; yield "Thank you for using the system!"; }
                case 12 -> {
                    displayDoctorsAbove600();
                    yield "Filtering completed.";
                }
                case 13 -> {
                    sortDoctorsByFee();
                    yield "Sorting completed.";
                }
                default -> "Invalid choice. Please enter a valid choice ie 1 - 11.";
            };
            System.out.println("\n" + message);
        }
        sc.close();
    }


    private static void showMenu() {
        System.out.println("""
            
            =====================================
               HOSPITAL APPOINTMENT MANAGEMENT
            =====================================
            
            1. Display All Doctors
            2. Search Doctor By Specialization
            3. Search Patient By ID
            4. Book Appointment
            5. Display All Appointments
            6. Search Appointment By ID
            7. Cancel Appointment
            8. Display Today's Appointments
            9. Generate Hospital Report
            10. Generate Async Report
            11. Exit
            12. Filter Doctors Above Rs. 600
            13. Sort Doctors By Fee
            """);
    }


    // ---------- MODULE 1: DOCTOR & PATIENT MANAGEMENT ----------


    private static void displayDoctors() {

        // Supplier: Supplies the doctor list
        Supplier<List<Doctor>> doctorSupplier =
                () -> doctors;

        // Function: Extracts doctor name
        Function<Doctor, String> getDoctorName =
                Doctor::name;

        // Consumer: Displays doctor details
        Consumer<Doctor> printer = d ->
                System.out.println(
                        "ID: " + d.id()
                                + " | Name: " + getDoctorName.apply(d)
                                + " | Specialization: " + d.specialization()
                                + " | Fee: Rs. " + d.fee()
                );

        System.out.println("\n========== DOCTOR LIST ==========");

        doctorSupplier.get().forEach(printer);
    }


    private static void searchDoctorBySpecialization() {
        String specialization = readText("Enter specialization: ");
        Predicate<Doctor> matches = d ->
                d.specialization().equalsIgnoreCase(specialization);

        List<Doctor> result = doctors.stream()
                .filter(matches)
                .toList();

        if (result.isEmpty()) System.out.println("No doctor found.");
        else result.forEach(System.out::println); // Method reference
    }

    private static void searchPatientById() {
        int id = readInt("Enter Patient ID: ");
        Optional<Patient> patient = Optional.ofNullable(patients.get(id));
        patient.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Patient not found.")
        );
    }

    private static void displayDoctorsAbove600() {
        System.out.println("\nDoctors with consultation fee above Rs. 600:");
        doctors.stream()
                .filter(d -> d.fee() > 600)
                .forEach(System.out::println);
    }

    private static void sortDoctorsByFee() {
        System.out.println("\nDoctors sorted by consultation fee:");
        doctors.stream()
                .sorted(Comparator.comparingDouble(Doctor::fee))
                .forEach(System.out::println);
    }

    // ---------- MODULE 2: APPOINTMENT BOOKING ----------

    private static void bookAppointment() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");

        int patientId = readInt("Enter Patient ID: ");
        int doctorId = readInt("Enter Doctor ID: ");

        Optional<Patient> patient = Optional.ofNullable(patients.get(patientId));
        Optional<Doctor> doctor = doctors.stream()
                .filter(d -> d.id() == doctorId)
                .findFirst();

        if (patient.isEmpty()) {
            System.out.println("Invalid Patient ID.");
            return;
        }
        if (doctor.isEmpty()) {
            System.out.println("Invalid Doctor ID.");
            return;
        }

        LocalDate date;
        LocalTime time;
        try {
            date = LocalDate.parse(readText("Enter Date (yyyy-MM-dd): "));
            time = LocalTime.parse(readText("Enter Time (HH:mm): "));
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date or time format.");
            return;
        }

        BookingResult result = createAppointment(patient.get(), doctor.get(), date, time);

        // Pattern matching with sealed interface (Java 21+).
        switch (result) {
            case BookingSuccess success -> printAppointment(success.appointment());
            case BookingFailure failure -> System.out.println(failure.message());
        }
    }

    private static BookingResult createAppointment(
            Patient patient, Doctor doctor, LocalDate date, LocalTime time) {

        boolean duplicate = appointments.values().stream()
                .anyMatch(a -> a.doctor().id() == doctor.id()
                        && a.date().equals(date)
                        && a.time().equals(time)
                        && a.status() == Status.BOOKED);

        if (duplicate) {
            return new BookingFailure(
                    "This doctor already has a booked appointment at that date and time.");
        }

        Appointment appointment = new Appointment(
                nextAppointmentId++, patient, doctor, date, time,
                doctor.fee(), Status.BOOKED);

        appointments.put(appointment.id(), appointment);
        return new BookingSuccess(appointment);
    }

    private static void printAppointment(Appointment a) {
        System.out.println("""

                ========== CONFIRMATION ==========
                """);
        System.out.println("Appointment ID : " + a.id());
        System.out.println("Patient Name   : " + a.patient().name());
        System.out.println("Doctor Name    : " + a.doctor().name());
        System.out.println("Appointment    : " + a.date().format(DATE_FORMAT));
        System.out.println("Time           : " + a.time().format(TIME_FORMAT));
        System.out.printf("Consultation Fee: Rs. %.2f%n", a.fee());
        System.out.println("Status         : " + a.status());
        System.out.println("\nAppointment booked successfully!");
    }

    private static void displayAllAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("No appointments available.");
            return;
        }
        appointments.values().forEach(Main::printAppointment);
    }

    private static void searchAppointmentById() {
        int id = readInt("Enter Appointment ID: ");
        Optional.ofNullable(appointments.get(id))
                .ifPresentOrElse(
                        Main::printAppointment,
                        () -> System.out.println("Appointment not found.")
                );
    }

    private static void cancelAppointment() {
        int id = readInt("Enter Appointment ID to cancel: ");
        Optional<Appointment> found = Optional.ofNullable(appointments.get(id));

        if (found.isEmpty()) {
            System.out.println("Appointment not found.");
            return;
        }

        Appointment appointment = found.get();
        if (appointment.status() == Status.CANCELLED) {
            System.out.println("Appointment is already cancelled.");
            return;
        }

        appointments.put(id, appointment.withStatus(Status.CANCELLED));
        System.out.println("Appointment cancelled successfully.");
    }

    private static void displayTodaysAppointments() {
        LocalDate today = LocalDate.now();
        List<Appointment> todays = appointments.values().stream()
                .filter(a -> a.date().equals(today)
                        && a.status() == Status.BOOKED)
                .toList();

        if (todays.isEmpty()) System.out.println("No appointments scheduled for today.");
        else todays.forEach(Main::printAppointment);
    }

    // ---------- MODULE 3: ANALYTICS & ASYNC REPORT ----------

    private static void generateHospitalReport() {
        var total = appointments.size();
        long booked = appointments.values().stream()
                .filter(a -> a.status() == Status.BOOKED).count();
        long cancelled = appointments.values().stream()
                .filter(a -> a.status() == Status.CANCELLED).count();

        var revenue = appointments.values().stream()
                .filter(a -> a.status() == Status.BOOKED)
                .mapToDouble(Appointment::fee)
                .sum();

        Map<String, Long> doctorWise = appointments.values().stream()
                .collect(Collectors.groupingBy(
                        a -> a.doctor().name(),
                        TreeMap::new,
                        Collectors.counting()));

        Optional<Map.Entry<String, Long>> busiestDoctor = doctorWise.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());

        System.out.println("""

                ========== HOSPITAL REPORT ==========
                """);
        System.out.println("Total Appointments     : " + total);
        System.out.println("Booked Appointments    : " + booked);
        System.out.println("Cancelled Appointments : " + cancelled);
        System.out.printf("Total Revenue          : Rs. %.2f%n", revenue);
        System.out.println("\nDoctor Wise Appointments:");
        if (doctorWise.isEmpty()) System.out.println("No appointment data.");
        else doctorWise.forEach((name, count) ->
                System.out.println(name + " : " + count));

        busiestDoctor.ifPresent(entry ->
                System.out.println("\nHighest appointments: " + entry.getKey()
                        + " (" + entry.getValue() + ")"));

        System.out.println("\nReport Generated Successfully!");
    }

    private static void generateAsyncReport() {
        System.out.println("\nGenerating report asynchronously...");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            // Two independent asynchronous tasks.
            CompletableFuture<String> statisticsTask =
                    CompletableFuture.supplyAsync(() -> {
                        long total = appointments.size();
                        long booked = appointments.values().stream()
                                .filter(a -> a.status() == Status.BOOKED).count();
                        long cancelled = appointments.values().stream()
                                .filter(a -> a.status() == Status.CANCELLED).count();
                        return "Total: " + total + " | Booked: " + booked
                                + " | Cancelled: " + cancelled;
                    }, executor);

            CompletableFuture<Double> revenueTask =
                    CompletableFuture.supplyAsync(() ->
                            appointments.values().stream()
                                    .filter(a -> a.status() == Status.BOOKED)
                                    .mapToDouble(Appointment::fee)
                                    .sum(), executor);

            // thenApply() transforms the result; thenAccept() consumes it.
            CompletableFuture<Void> report = statisticsTask.thenCombine(
                    revenueTask,
                    (statistics, revenue) -> """
                            ========== ASYNC HOSPITAL REPORT ==========
                            %s
                            Total Revenue: Rs. %.2f
                            ==========================================
                            """.formatted(statistics, revenue)
            ).thenApply(String::strip)
             .thenAccept(System.out::println);

            // Callable and Future demonstration as required by the assessment.
            Callable<Integer> appointmentCountTask = appointments::size;
            Future<Integer> countFuture = executor.submit(appointmentCountTask);
            System.out.println("Callable/Future appointment count: " + countFuture.get());

            report.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Report generation interrupted.");
        } catch (ExecutionException e) {
            System.out.println("Could not generate report: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
    }

    // ---------- INPUT HELPERS ----------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().strip();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        String value = sc.nextLine().strip();
        while (value.isBlank()) {
            System.out.print("Value cannot be blank. " + prompt);
            value = sc.nextLine().strip();
        }
        return value;
    }
}
