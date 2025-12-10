package com.eventplatform.user_service.controller;

import com.eventplatform.user_service.entity.User;
import com.eventplatform.user_service.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/test")
    public String test() {
        return "User-Service secure endpoint";
    }

    @GetMapping
    public List<User> getAll() {
        return userRepository.findAll();
    }
}
