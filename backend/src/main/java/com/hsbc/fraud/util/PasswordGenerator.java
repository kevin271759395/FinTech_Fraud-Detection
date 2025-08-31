package com.hsbc.fraud.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    /*
     * Encoded password for 'admin': $2a$10$s8gEhirzdEDWaandx9.ycuzq2lKTt5u6vNI8xQuX1txjHHbWV9yCW
    Matches test: true
     */
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "admin";
        String encodedPassword = encoder.encode(password);
        System.out.println("Encoded password for 'admin': " + encodedPassword);
        System.out.println("Matches test: " + encoder.matches(password, encodedPassword));
    }
}