package com.dprms.model;

/**
 * Represents a clinic user (Doctor or Nurse) who can log into the system.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String role;
    private int failedAttempts;

    public User() {
    }

    public User(int id, String username, String passwordHash, String role, int failedAttempts) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.failedAttempts = failedAttempts;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public boolean isDoctor() {
        return "Doctor".equals(role);
    }

    public boolean isNurse() {
        return "Nurse".equals(role);
    }
}
