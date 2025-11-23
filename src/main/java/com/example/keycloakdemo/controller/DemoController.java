
package com.example.keycloakdemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DemoController {
    @GetMapping("/admin")
    public String adminEndpoint() {
        System.out.println("Admin endpoint accessed");
        return "Hello ADMIN";
    }

    @GetMapping("/user")
    public String userEndpoint() {
        System.out.println("User endpoint accessed");
        return "Hello USER";
    }

    @GetMapping("/moderator")
    public String moderatorEndpoint() {
        System.out.println("Moderator endpoint accessed");
        return "Hello MODERATOR";
    }
}
