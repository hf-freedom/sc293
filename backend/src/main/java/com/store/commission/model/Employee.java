package com.store.commission.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Employee {
    private Long id;
    private String name;
    private String phone;
    private String position;
    private LocalDate joinDate;
    private LocalDate resignDate;
    private String status;
    
    public Employee() {}
    
    public Employee(Long id, String name, String phone, String position, LocalDate joinDate) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.position = position;
        this.joinDate = joinDate;
        this.status = "ACTIVE";
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }
    public LocalDate getResignDate() { return resignDate; }
    public void setResignDate(LocalDate resignDate) { this.resignDate = resignDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
