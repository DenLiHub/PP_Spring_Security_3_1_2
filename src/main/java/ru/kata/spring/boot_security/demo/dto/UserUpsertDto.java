package ru.kata.spring.boot_security.demo.dto;

import java.util.Set;

public class UserUpsertDto {
    private String username;
    private String password;
    private Set<Long> roleIds;

    public UserUpsertDto() {}

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Set<Long> getRoleIds() { return roleIds; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRoleIds(Set<Long> roleIds) { this.roleIds = roleIds; }
}