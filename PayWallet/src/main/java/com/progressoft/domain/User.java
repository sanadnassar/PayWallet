package com.progressoft.domain;

public class User {
    private final int id;
    private String username;
    private String email;
    private String passwordHash;

    public User(int ID, String Username, String Email, String PasswordHash) {
        this.id = ID;
        this.username = Username;
        this.email = Email;
        this.passwordHash = PasswordHash;
    }

    public int getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getEmail() {
        return this.email;
    }

    public void setUsername(String newUsername) {
        this.username = newUsername;
    }

    public void setEmail(String newEmail) {
        this.email = newEmail;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

}
