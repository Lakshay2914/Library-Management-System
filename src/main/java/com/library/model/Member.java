package com.library.model;

import java.time.LocalDate;

public class Member {
    private int id;
    private String name;
    private String email;
    private String phone;
    private LocalDate joinedDate;

    // Constructors
    public Member() {}

    public Member(String name, String email, String phone, LocalDate joinedDate) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.joinedDate = joinedDate;
    }

    public Member(int id, String name, String email, String phone, LocalDate joinedDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.joinedDate = joinedDate;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getJoinedDate() { return joinedDate; }
    public void setJoinedDate(LocalDate joinedDate) { this.joinedDate = joinedDate; }
}
