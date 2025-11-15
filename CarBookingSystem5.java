import java.util.*;
import java.time.LocalDate;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Collectors;

public class CarBookingSystem5 {
    // User Class
    static class User {
        String userId;
        String username;
        String passwordHash;
        UserRole role;
        String email;

        enum UserRole {
            CUSTOMER, ADMIN
        }

        public User(String username, String password, String email, UserRole role) {
            this.userId = UUID.randomUUID().toString();
            this.username = username;
            this.passwordHash = hashPassword(password);
            this.email = email;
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

    // Car Class
    static class Car {
        String carId;
        String name;
        String model;
        double pricePerDay;
        String location;
        boolean isAvailable;
        CarType type;

        enum CarType {
            SEDAN, SUV, HATCHBACK, LUXURY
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

        @Override
        public String toString() {
            return name + " " + model + " (" + type + ") - $" + pricePerDay + "/day";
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
            PENDING, CONFIRMED, CANCELLED
        }

        public Booking(User user, Car car, LocalDate startDate, LocalDate endDate) {
            this.bookingId = UUID.randomUUID().toString();
            this.user = user;
            this.car = car;
            this.startDate = startDate;
            this.endDate = endDate;
            this.totalCost = calculateTotalCost();
            this.status = BookingStatus.PENDING;
        }

        private double calculateTotalCost() {
            long days = startDate.until(endDate).getDays();
            return car.pricePerDay * days;
        }
    }

    // Car Booking Manager
    static class CarBookingManager {
        private List<User> users = new ArrayList<>();
        private List<Car> cars = new ArrayList<>();
        private List<Booking> bookings = new ArrayList<>();

        // User Registration
        public User registerUser(String username, String password, String email, User.UserRole role) {
            User newUser = new User(username, password, email, role);
            users.add(newUser);
            return newUser;
        }

        // Add Car
        public Car addCar(String name, String model, double price, String location, Car.CarType type) {
            Car newCar = new Car(name, model, price, location, type);
            cars.add(newCar);
            return newCar;
        }

        // Book Car
        public Booking bookCar(User user, Car car, LocalDate startDate, LocalDate endDate) {
            if (!car.isAvailable) {
                System.out.println("Car is not available");
                return null;
            }

            Booking newBooking = new Booking(user, car, startDate, endDate);
            newBooking.status = Booking.BookingStatus.CONFIRMED;
            car.isAvailable = false;
            bookings.add(newBooking);
            return newBooking;
        }

        // Search Cars
        public List<Car> searchCars(String location, Car.CarType type) {
            return cars.stream()
                .filter(car -> 
                    car.isAvailable && 
                    car.location.equalsIgnoreCase(location) && 
                    car.type == type)
                .collect(Collectors.toList());
        }

        // Print All Bookings
        public void printBookings() {
            for (Booking booking : bookings) {
                System.out.println("Booking ID: " + booking.bookingId);
                System.out.println("User: " + booking.user.username);
                System.out.println("Car: " + booking.car);
                System.out.println("Dates: " + booking.startDate + " to " + booking.endDate);
                System.out.println("Total Cost: $" + booking.totalCost);
                System.out.println("Status: " + booking.status);
                System.out.println("--------------------");
            }
        }
    }

    // Main Method
    public static void main(String[] args) {
        CarBookingManager manager = new CarBookingManager();

        // Register Users
        User customer = manager.registerUser("johndoe", "password123", "john@example.com", User.UserRole.CUSTOMER);
        User admin = manager.registerUser("admin", "adminpass", "admin@example.com", User.UserRole.ADMIN);

        // Add Cars
        Car sedan = manager.addCar("Toyota", "Camry", 50.0, "New York", Car.CarType.SEDAN);
        Car suv = manager.addCar("Ford", "Explorer", 75.0, "Los Angeles", Car.CarType.SUV);
        Car luxury = manager.addCar("Mercedes", "S-Class", 150.0, "Chicago", Car.CarType.LUXURY);

        // Book a Car
        Booking booking1 = manager.bookCar(customer, sedan, LocalDate.now(), LocalDate.now().plusDays(3));
        Booking booking2 = manager.bookCar(admin, luxury, LocalDate.now().plusDays(5), LocalDate.now().plusDays(8));

        // Search Cars
        System.out.println("\nAvailable Cars in New York (Sedan):");
        List<Car> availableCars = manager.searchCars("New York", Car.CarType.SEDAN);
        availableCars.forEach(System.out::println);

        // Print Bookings
        System.out.println("\nAll Bookings:");
        manager.printBookings();
    }
}