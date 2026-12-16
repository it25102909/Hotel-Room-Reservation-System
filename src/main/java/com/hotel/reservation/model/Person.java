package com.hotel.reservation.model;

public abstract class Person implements Storable {
    private String userId;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String role;

    public Person(String userId, String username, String password, String name, String email, String phone, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public abstract String displayDetails();

    @Override
    public String toFileString() {
        return userId + "," + username + "," + password + "," + name + "," + email + "," + phone + "," + role;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}