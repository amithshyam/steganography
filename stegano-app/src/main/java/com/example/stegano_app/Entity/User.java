package com.example.stegano_app.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users") // careful: "user" is a reserved keyword in some DBs (like MySQL/Postgres)
// Better to rename it to "users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="user_id")
    private Long user_id;

    @Column(name="name", nullable = false)
    private String name;

    @Column(name="email", nullable = false, unique = true)
    private String mail;

    @Column(name="password", nullable = false)
    private String pass;

    @Enumerated(EnumType.STRING) // Stores enum as "SENDER" / "RECEIVER"
    @Column(name="role", nullable = false)
    private Role role;   // ✅ Use your own enum, not EnumType

    // Default constructor
    public User() {}

    // Parameterized constructor
    public User(Long user_id, String name, String mail, String pass, Role role) {
        this.user_id = user_id;
        this.name = name;
        this.mail = mail;
        this.pass = pass;
        this.role = role;
    }

    // Getters and Setters
    public Long getUser_id() {
        return user_id;
    }

    public void setUser_id(Long user_id) {
        this.user_id = user_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
