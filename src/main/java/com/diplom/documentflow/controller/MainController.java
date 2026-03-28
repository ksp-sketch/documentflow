package com.diplom.documentflow.controller;

import com.diplom.documentflow.model.Document;
import com.diplom.documentflow.model.User;
import com.diplom.documentflow.service.DocumentService;
import com.diplom.documentflow.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class MainController {

    private final DocumentService documentService;
    private final UserService userService;

    public MainController(DocumentService documentService, UserService userService) {
        this.documentService = documentService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String index(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());

        List<Document> myDocuments = documentService.findByAuthor(user);
        List<Document> waitingForMe = documentService.findByCurrentApprover(user);

        model.addAttribute("user", user);
        model.addAttribute("myDocumentsCount", myDocuments.size());
        model.addAttribute("waitingCount", waitingForMe.size());

        return "index";
    }
}