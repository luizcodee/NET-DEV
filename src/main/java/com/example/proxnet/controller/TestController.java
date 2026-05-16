package com.example.proxnet.controller;

import com.example.proxnet.service.PasswordService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final PasswordService passwordService;

    public TestController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    @GetMapping("/hash/{password}")
    public String generateHash(@PathVariable String password) {
        return passwordService.hashPassword(password);
    }

    @GetMapping("/verify")
    public String verifyPassword(@RequestParam String plain, @RequestParam String hash) {
        boolean matches = passwordService.verifyPassword(plain, hash);
        return "Match: " + matches;
    }
}
