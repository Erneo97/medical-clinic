package com.github.erneo97.medical_clinic;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordDecoder {
    public static void main(String[] args) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String  password = "admin";
        String result = passwordEncoder.encode(password);
        System.out.println(String.format("Your password: %s", result));
    }
}
