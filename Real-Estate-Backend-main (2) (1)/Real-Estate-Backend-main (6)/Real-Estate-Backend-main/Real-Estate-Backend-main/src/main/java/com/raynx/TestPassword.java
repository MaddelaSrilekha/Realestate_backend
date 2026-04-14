
package com.raynx;


import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class TestPassword {
//    public static void main(String[] args) {
//        System.out.println(new BCryptPasswordEncoder().encode("admin123"));
//    }
public static void main(String[] args) {
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    System.out.println(passwordEncoder.encode("123456"));
}
}