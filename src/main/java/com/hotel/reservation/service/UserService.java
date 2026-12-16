package com.hotel.reservation.service;

import com.hotel.reservation.model.Admin;
import com.hotel.reservation.model.Customer;
import com.hotel.reservation.model.Person;
import com.hotel.reservation.util.FileHandler;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private static final String USERS_FILE = "data/users.txt";
    private final FileHandler fileHandler;

    public UserService(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    public List<Person> getAllUsers() {
        List<Person> users = new ArrayList<>();
        for (String line : fileHandler.readLines(USERS_FILE)) {
            String[] parts = line.split(",");
            if (parts.length >= 7) {
                String id = parts[0].trim();
                String username = parts[1].trim();
                String password = parts[2].trim();
                String name = parts[3].trim();
                String email = parts[4].trim();
                String phone = parts[5].trim();
                String role = parts[6].trim();

                if ("ADMIN".equalsIgnoreCase(role)) {
                    users.add(new Admin(id, username, password, name, email, phone));
                } else {
                    users.add(new Customer(id, username, password, name, email, phone));
                }
            }
        }
        return users;
    }

    public Person authenticate(String username, String password) {
        for (Person user : getAllUsers()) {
            if (user.getUsername().equalsIgnoreCase(username.trim()) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public Person findById(String userId) {
        for (Person user : getAllUsers()) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    public void registerCustomer(String username, String password, String name, String email, String phone) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()
                || name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("All fields are required.");
        }

        List<Person> existingUsers = getAllUsers();
        for (Person u : existingUsers) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                throw new IllegalArgumentException("Username already exists. Please choose another.");
            }
        }

        String newId = generateNextUserId(existingUsers);
        Customer customer = new Customer(newId, username.trim(), password.trim(), name.trim(), email.trim(), phone.trim());
        fileHandler.appendLine(USERS_FILE, customer.toFileString());
    }

    public Person updateProfile(String userId, String name, String email, String phone, String password) {
        List<Person> users = getAllUsers();
        Person updatedPerson = null;
        List<String> lines = new ArrayList<>();

        for (Person user : users) {
            if (user.getUserId().equals(userId)) {
                user.setName(name.trim());
                user.setEmail(email.trim());
                user.setPhone(phone.trim());
                if (password != null && !password.trim().isEmpty()) {
                    user.setPassword(password.trim());
                }
                updatedPerson = user;
            }
            lines.add(user.toFileString());
        }
        fileHandler.writeLines(USERS_FILE, lines, false);
        return updatedPerson;
    }

    private String generateNextUserId(List<Person> users) {
        int max = 0;
        for (Person u : users) {
            if (u.getUserId().startsWith("U")) {
                try {
                    int num = Integer.parseInt(u.getUserId().substring(1));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("U%03d", max + 1);
    }
}