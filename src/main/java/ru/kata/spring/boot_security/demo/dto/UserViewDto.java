package ru.kata.spring.boot_security.demo.dto;

import java.util.List;

public class UserViewDto {
    private long id;
    private String username;
    private List<String> roles;

    public UserViewDto() {}

    public UserViewDto(long id, String username, List<String> roles) {
        this.id = id;
        this.username = username;
        this.roles = roles;
    }

    public long getId() { return id; }
    public String getUsername() { return username; }
    public List<String> getRoles() { return roles; }

    public void setId(long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}