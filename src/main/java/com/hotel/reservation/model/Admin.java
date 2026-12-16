package com.hotel.reservation.model;

public class Admin extends Person {
    private String accessLevel;

    public Admin(String userId, String username, String password, String name, String email, String phone) {
        super(userId, username, password, name, email, phone, "ADMIN");
        this.accessLevel = "FULL_ACCESS";
    }

    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }

    @Override
    public String displayDetails() {
        return "Admin [" + getUserId() + "] - " + getName() + " (" + accessLevel + ")";
    }
}