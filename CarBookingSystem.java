import java.util.*;
import java.time.LocalDate;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CarBookingSystem {
    // User Class (remains the same as previous implementation)
    static class User {
        String userId;
        String username;
        String passwordHash;
        UserRole role;
        String email;
        String phoneNumber;

        enum UserRole {
            CUSTOMER, ADMIN
        }

        public User(String username, String password, String email, String phoneNumber, UserRole role) {
            this.userId = UUID.randomUUID().toString();
            this.username = username;
            this.passwordHash = hashPassword(password);
            this.email = email;
            this.phoneNumber = phoneNumber;
            this.role = role;
        }

        private String hashPassword(String password) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] hashBytes = md.digest(password.getBytes());
                StringBuilder sb = new StringBuilder();
                for (byte b : hashBytes) {
                    sb.append(String.format("%02x", b));
                }
                return sb.toString();
            } catch (NoSuchAlgorithmException e) {
                return null;
            }
        }
    }

    // Car Class (modified with Indian cities)
    static class Car {
        String carId;
        String name;
        String model;
        double pricePerDay;
        String location;
        boolean isAvailable;
        CarType type;

        enum CarType {
            SEDAN, SUV, HATCHBACK, LUXURY, COMPACT
        }

        public Car(String name, String model, double pricePerDay, String location, CarType type) {
            this.carId = UUID.randomUUID().toString();
            this.name = name;
            this.model = model;
            this.pricePerDay = pricePerDay;
            this.location = location;
            this.type = type;
            this.isAvailable = true;
        }

        public boolean isAvailable() {
            return isAvailable;
        }

        @Override
        public String toString() {
            return name + " " + model + " (" + type + ") - ₹" + pricePerDay + "/day";
        }
    }

    // Booking Class
    static class Booking {
        String bookingId;
        User user;
        Car car;
        LocalDate startDate;
        LocalDate endDate;
        double totalCost;
        BookingStatus status;

        enum BookingStatus {
            CONFIRMED, CANCELLED
        }

        public Booking(User user, Car car, LocalDate startDate, LocalDate endDate, double totalCost) {
            this.bookingId = UUID.randomUUID().toString();
            this.user = user;
            this.car = car;
            this.startDate = startDate;
            this.endDate = endDate;
            this.totalCost = totalCost;
            this.status = BookingStatus.CONFIRMED;
        }
    }
     // Main method
     public static void main(String[] args) {
        CarBookingManager manager = new CarBookingManager();
        manager.mainMenu();
    }
    // Car Booking Manager
    static class CarBookingManager {
        private List<User> users = new ArrayList<>();
        private List<Car> cars = new ArrayList<>();
        private List<Booking> bookings = new ArrayList<>();
        private Scanner scanner = new Scanner(System.in);

        // Method to add a car
        public void addCar(String name, String model, double pricePerDay, String location, Car.CarType type) {
            Car newCar = new Car(name, model, pricePerDay, location, type);
            cars.add(newCar);
        }

        // Initial setup method
        public void initializeSystem() {
            // Add some initial cars in Indian cities
            addCar("Maruti Suzuki", "Swift", 1200, "Mumbai", Car.CarType.HATCHBACK);
            addCar("Hyundai", "Creta", 1800, "Bangalore", Car.CarType.SUV);
            addCar("Tata", "Nexon", 1500, "Delhi", Car.CarType.COMPACT);
            addCar("Honda", "City", 2000, "Pune", Car.CarType.SEDAN);
            addCar("Mercedes", "GLA", 4000, "Chennai", Car.CarType.LUXURY);
        }

        // User Registration with more details
        public User registerUser() {
            System.out.println("\n--- User Registration ---");
            System.out.print("Enter Username: ");
            String username = scanner.nextLine();
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();
            System.out.print("Enter Email: ");
            String email = scanner.nextLine();
            System.out.print("Enter Phone Number: ");
            String phoneNumber = scanner.nextLine();

            User newUser = new User(username, password, email, phoneNumber, User.UserRole.CUSTOMER);
            users.add(newUser);
            System.out.println("Registration Successful! Welcome, " + username);
            return newUser;
        }

        // User Login
        public User loginUser() {
            System.out.println("\n--- User Login ---");
            System.out.print("Enter Username: ");
            String username = scanner.nextLine();
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            String hashedPassword = hashPassword(password);
            for (User user : users) {
                if (user.username.equals(username) && user.passwordHash.equals(hashedPassword)) {
                    System.out.println("Login Successful!");
                    return user;
                }
            }
            System.out.println("Invalid Credentials");
            return null;
        }

        // Helper method for password hashing
        private String hashPassword(String password) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] hashBytes = md.digest(password.getBytes());
                StringBuilder sb = new StringBuilder();
                for (byte b : hashBytes) {
                    sb.append(String.format("%02x", b));
                }
                return sb.toString();
            } catch (NoSuchAlgorithmException e) {
                return null;
            }
        }

        // Method to search cars based on location and type
        public List<Car> searchCars(String location, Car.CarType type) {
            return cars.stream()
                .filter(car -> car.location.equalsIgnoreCase(location) && car.type == type && car.isAvailable())
                .collect(Collectors.toList());
        }

        // Method to book a car
        public Booking bookCar(User user, Car car, LocalDate startDate, LocalDate endDate) {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            double totalCost = daysBetween * car.pricePerDay;
            Booking newBooking = new Booking(user, car, startDate, endDate, totalCost);
            bookings.add(newBooking);
            car.isAvailable = false;
            return newBooking;
        }

        // Book Car with more interactive process
        public Booking bookCarInteractive(User user) {
            System.out.println("\n--- Car Booking ---");
            
            // Show available locations
            Set<String> locations = cars.stream()
                .filter(Car::isAvailable)
                .map(car -> car.location)
                .collect(Collectors.toSet());
            
            System.out.println("Available Locations: " + locations);
            System.out.print("Enter Location: ");
            String location = scanner.nextLine();

            // Show car types
            System.out.println("Car Types:");
            for (Car.CarType type : Car.CarType.values()) {
                System.out.println(type);
            }
            System.out.print("Enter Car Type: ");
            Car.CarType type = Car.CarType.valueOf(scanner.nextLine().toUpperCase());

            // Search available cars
            List<Car> availableCars = searchCars(location, type);
            
            if (availableCars.isEmpty()) {
                System.out.println("No cars available in the selected location and type.");
                return null;
            }

            // Display available cars
            System.out.println("\nAvailable Cars:");
            for (int i = 0; i < availableCars.size(); i++) {
                System.out.println((i + 1) + ". " + availableCars.get(i));
            }

            // Select car
            System.out.print("Enter Car Number: ");
            int carChoice = Integer.parseInt(scanner.nextLine()) - 1;
            Car selectedCar = availableCars.get(carChoice);

            // Date input with validation
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate startDate, endDate;

            while (true) {
                try {
                    System.out.print("Enter Start Date (dd/MM/yyyy): ");
                    startDate = LocalDate.parse(scanner.nextLine(), formatter);
                    
                    System.out.print("Enter End Date (dd/MM/yyyy): ");
                    endDate = LocalDate.parse(scanner.nextLine(), formatter);

                    if (endDate.isBefore(startDate)) {
                        System.out.println("End date must be after start date. Please try again.");
                        continue;
                    }
                    break;
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid date format. Please use dd/MM/yyyy.");
                }
            }

            // Create booking
            Booking newBooking = bookCar(user, selectedCar, startDate, endDate);
            if (newBooking != null) {
                System.out.println("Booking Successful!");
                System.out.println("Total Cost: ₹" + newBooking.totalCost);
            }
            return newBooking;
        }

        // Rest of the methods remain the same as previous implementation
        
        // Main menu
        public void mainMenu() {
            initializeSystem();
            while (true) {
                System.out.println("\n--- Car Rental System ---");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter Choice: ");

                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        registerUser();
                        break;
                    case "2":
                        User loggedInUser = loginUser();
                        if (loggedInUser != null) {
                            userMenu(loggedInUser);
                        }
                        break;
                    case "3":
                        System.out.println("Thank you for using Car Rental System!");
                        return;
                    default:
                        System.out.println("Invalid Choice");
                }
            }
        }

        // User menu after login
        private void userMenu(User user) {
            while (true) {
                System.out.println("\n--- User Menu ---");
                System.out.println("1. Book a Car");
                System.out.println("2. View My Bookings");
                System.out.println("3. Logout");
                System.out.print("Enter Choice: ");

                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        bookCarInteractive(user);
                        break;
                    case "2":
                        viewUserBookings(user);
                        break;
                    case "3":
                        return;
                    default:
                        System.out.println("Invalid Choice");
                }
            }
        }

        // View user's bookings
        private void viewUserBookings(User user) {
            List<Booking> userBookings = bookings.stream()
                .filter(booking -> booking.user.userId.equals(user.userId))
                .collect(Collectors.toList());

            if (userBookings.isEmpty()) {
                System.out.println("No bookings found.");
                return;
            }

            System.out.println("\n--- Your Bookings ---");
            for (Booking booking : userBookings) {
                System.out.println("Booking ID: " + booking.bookingId);
                System.out.println("Car: " + booking.car);
                System.out.println("Dates: " + booking.startDate + " to " + booking.endDate);
                System.out.println("Total Cost: ₹" + booking.totalCost);
                System.out.println("Status: " + booking.status);
                System.out.println("--------------------");
            }
        }

       
    }
}