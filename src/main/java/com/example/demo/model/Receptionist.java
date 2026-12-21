package com.example.demo.model;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import java.util.List;

public class Receptionist extends User {
    public Receptionist(String username, String encodedPassword) {
        super(username, encodedPassword, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }
}
