package com.hotel.reservation.model;

public class Customer extends Person {
    private String membershipTier;

    public Customer(String userId, String username, String password, String name, String email, String phone) {
        super(userId, username, password, name, email, phone, "CUSTOMER");
        this.membershipTier = "STANDARD";
    }

    public String getMembershipTier() { return membershipTier; }
    public void setMembershipTier(String membershipTier) { this.membershipTier = membershipTier; }

    @Override
    public String displayDetails() {
        return "Customer [" + getUserId() + "] - " + getName() + " (" + membershipTier + " Member)";
    }
}