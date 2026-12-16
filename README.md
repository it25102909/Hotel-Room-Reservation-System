# Hotel Room Reservation System (SE1020)

A web-based Hotel Room Reservation System developed using **Java Spring Boot**, **Thymeleaf**, **Bootstrap 5**, and **plain text file I/O** (`BufferedReader` / `BufferedWriter`) without a relational database.

## Features
- **Role-Based Authentication:** Customer registration, login, and profile management (`users.txt`).
- **Room Catalogue & Search:** Filter available Standard, Deluxe, and Suite rooms by type, price, and date availability (`rooms.txt`).
- **Reservation CRUD:** Create, view, update, and cancel bookings with automatic price calculation and double-booking prevention (`reservations.txt`).
- **Admin Dashboard:** Search all reservations by ID, customer name, or date, and manage hotel rooms.

## OOP Concepts Applied
- **Abstraction:** `Storable` interface and abstract `Person` and `Room` base classes.
- **Encapsulation:** Private fields with getter/setter validations (e.g., check-out date validation, guest capacity checks).
- **Inheritance:** `Customer` and `Admin` extend `Person`; `StandardRoom`, `DeluxeRoom`, and `SuiteRoom` extend `Room`.
- **Polymorphism:** Overridden `calculatePrice(long nights)` across room types and `displayDetails()` across user roles.

## Default Login Credentials
- **Admin:** `admin` / `admin123`
- **Customer:** `kamal` / `kamal123`