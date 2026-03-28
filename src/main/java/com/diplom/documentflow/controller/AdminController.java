package com.diplom.documentflow.controller;

import com.diplom.documentflow.model.Role;
import com.diplom.documentflow.model.User;
import com.diplom.documentflow.service.DocumentService;
import com.diplom.documentflow.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final DocumentService documentService;

    public AdminController(UserService userService, DocumentService documentService) {
        this.userService = userService;
        this.documentService = documentService;
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role) {
        User user = userService.findById(id);
        if (user != null) {
            user.setRole(role);
            userService.save(user);
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/documents")
    public String allDocuments(Model model) {
        model.addAttribute("documents", documentService.findAll());
        model.addAttribute("title", "Все документы");
        return "documents/list";
    }
}