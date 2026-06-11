package com.workflow.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import com.workflow.service.UserService;
import com.workflow.service.UserService.User;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    public static class LoginRequest {
        public String email;
        public String password;
    }

    public static class RegisterRequest {
        public String name;
        public String email;
        public String password;
        public String provider;
    }

    public static class SsoRequest {
        public String name;
        public String email;
        public String provider;
    }

    public static class AuthResponse {
        public String token;
        public String email;
        public String name;
        public String provider;
        public String message;

        public AuthResponse(String token, String email, String name, String provider, String message) {
            this.token = token;
            this.email = email;
            this.name = name;
            this.provider = provider;
            this.message = message;
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (req.email == null || req.password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email y contraseña requeridos"));
        }

        Optional<User> optUser = userService.findByEmail(req.email);
        if (optUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Usuario no encontrado"));
        }

        User user = optUser.get();
        if (!"LOCAL".equals(user.getProvider())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Este correo está registrado con " + user.getProvider() + ". Por favor inicia sesión con ese proveedor."));
        }

        if (!req.password.equals(user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Contraseña incorrecta"));
        }

        String token = "mock-jwt-token-" + UUID.randomUUID().toString();
        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getName(), user.getProvider(), "Inicio de sesión exitoso"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (req.email == null || req.name == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Nombre y email son requeridos"));
        }

        Optional<User> existing = userService.findByEmail(req.email);
        if (existing.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "El correo electrónico ya está registrado"));
        }

        String provider = req.provider != null ? req.provider : "LOCAL";
        User user = userService.registerUser(req.name, req.email, req.password, provider);
        
        String token = "mock-jwt-token-" + UUID.randomUUID().toString();
        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getName(), user.getProvider(), "Registro exitoso"));
    }

    @PostMapping("/sso")
    public ResponseEntity<?> ssoLogin(@RequestBody SsoRequest req) {
        if (req.email == null || req.name == null || req.provider == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Faltan parámetros de SSO"));
        }

        Optional<User> optUser = userService.findByEmail(req.email);
        User user;
        if (optUser.isPresent()) {
            user = optUser.get();
        } else {
            user = userService.registerUser(req.name, req.email, "", req.provider);
        }

        String token = "mock-jwt-token-" + UUID.randomUUID().toString();
        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getName(), user.getProvider(), "Inicio de sesión SSO exitoso"));
    }
}
