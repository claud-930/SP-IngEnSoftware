package com.workflow.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {
    public static class User {
        private String name;
        private String email;
        private String password;
        private String provider; // "LOCAL", "GOOGLE", "ICLOUD"

        public User(String name, String email, String password, String provider) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.provider = provider;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
    }

    private final Map<String, User> users = new ConcurrentHashMap<>();

    public UserService() {
        // Pre-populate default user
        users.put("usuario@flowgov.com", new User("Usuario Demostracion", "usuario@flowgov.com", "clave123", "LOCAL"));
    }

    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return Optional.ofNullable(users.get(email.toLowerCase().trim()));
    }

    public User registerUser(String name, String email, String password, String provider) {
        String key = email.toLowerCase().trim();
        User user = new User(name, key, password, provider);
        users.put(key, user);
        return user;
    }
}
