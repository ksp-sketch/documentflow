package com.diplom.documentflow.controller;

import com.diplom.documentflow.model.Role;
import com.diplom.documentflow.model.User;
import com.diplom.documentflow.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email,
                           @RequestParam String fullName,
                           @RequestParam String password,
                           Model model) {
        if (!email.endsWith("@ithub.ru")) {
            model.addAttribute("error", "Только корпоративная почта @ithub.ru");
            return "register";
        }

        if (userService.findByEmail(email) != null) {
            model.addAttribute("error", "Пользователь уже существует");
            return "register";
        }

        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPassword(password);
        user.setRole(Role.EMPLOYEE);
        userService.save(user);

        return "redirect:/login";
    }
}