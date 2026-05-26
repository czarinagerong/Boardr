package com.boardr.model;

public class User {
    private String name;
    private String email;
    private String password;
    private String role; // "Tenant" or "Landlord"
    private String profileImage;

    public User(String name, String email, String password, String role, String profileImage) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.profileImage = profileImage;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getProfileImage() { return profileImage; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
}
