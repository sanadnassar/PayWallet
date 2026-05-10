package com.progressoft.domain;

public class User {
    private long id;
    private String username;
    private String email;
    private String passwordHash;

    public User(long id, String username, String email, String passwordHash) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public long getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getEmail() {
        return this.email;
    }

    // I had to add this so im able to create user object in UserRepository in save user otherwise i cant access the password
    // may look into other ways to implement it
    public String getPasswordHash() {
        return this.passwordHash;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // Had to create the setter in order for the query
    // user.setId(generatedKeys.getLong(1)) to work
    public void setId(long id) {
        this.id = id;
    }

}
