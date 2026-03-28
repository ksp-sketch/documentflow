package com.diplom.documentflow.controller;

import com.diplom.documentflow.model.Document;
import com.diplom.documentflow.model.DocumentStatus;
import com.diplom.documentflow.model.User;
import com.diplom.documentflow.service.DocumentService;
import com.diplom.documentflow.service.HistoryService;
import com.diplom.documentflow.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final UserService userService;
    private final HistoryService historyService;

    public DocumentController(DocumentService documentService,
                              UserService userService,
                              HistoryService historyService) {
        this.documentService = documentService;
        this.userService = userService;
        this.historyService = historyService;
    }

    @GetMapping("/create")
    public String createForm() {
        return "documents/choose-type";
    }

    @GetMapping("/create/statement")
    public String createStatementForm(Model model) {
        model.addAttribute("type", "STATEMENT");
        return "documents/form-statement";
    }

    @GetMapping("/create/memo")
    public String createMemoForm(Model model) {
        model.addAttribute("type", "MEMO");
        return "documents/form-memo";
    }

    @GetMapping("/create/approval-request")
    public String createApprovalRequestForm(Model model) {
        model.addAttribute("type", "APPROVAL_REQUEST");
        return "documents/form-approval";
    }

    @PostMapping("/save")
    public String saveDocument(@RequestParam String type,
                               @RequestParam String title,
                               @RequestParam String department,
                               @RequestParam String deadline,
                               @RequestParam(required = false) String formData,
                               @RequestParam(required = false) MultipartFile file,
                               @AuthenticationPrincipal UserDetails userDetails) throws IOException {

        User author = userService.findByEmail(userDetails.getUsername());

        Document document = new Document();
        document.setTitle(title);
        document.setType(type);
        document.setDepartment(department);
        document.setDeadline(LocalDateTime.parse(deadline + "T00:00:00"));
        document.setStatus(DocumentStatus.CREATED);

        if (formData != null) {
            document.setFormData(formData);
        }

        if (file != null && !file.isEmpty()) {
            String uploadDir = "uploads/";
            Files.createDirectories(Paths.get(uploadDir));
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);
            Files.write(filePath, file.getBytes());
            document.setFilePath(filePath.toString());
        }

        Document saved = documentService.save(document, author);
        documentService.sendForApproval(saved);

        return "redirect:/documents/my";
    }

    @GetMapping("/my")
    public String myDocuments(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        List<Document> documents = documentService.findByAuthor(user);
        model.addAttribute("documents", documents);
        model.addAttribute("title", "Мои документы");
        return "documents/list";
    }

    @GetMapping("/waiting")
    public String waitingApproval(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        List<Document> documents = documentService.findByCurrentApprover(user);
        model.addAttribute("documents", documents);
        model.addAttribute("title", "Ждут моего согласования");
        return "documents/list";
    }

    @GetMapping("/{id}")
    public String viewDocument(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Document document = documentService.findById(id);
        if (document == null) {
            return "redirect:/";
        }

        User currentUser = userService.findByEmail(userDetails.getUsername());
        boolean canApprove = document.getCurrentApprover() != null &&
                document.getCurrentApprover().getId().equals(currentUser.getId());

        List<com.diplom.documentflow.model.History> history = historyService.getHistoryByDocument(document);
        model.addAttribute("document", document);
        model.addAttribute("history", history);
        model.addAttribute("canApprove", canApprove);

        return "documents/card";
    }

    @PostMapping("/{id}/approve")
    public String approveDocument(@PathVariable Long id,
                                  @RequestParam String comment,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        User approver = userService.findByEmail(userDetails.getUsername());
        Document document = documentService.findById(id);

        if (document != null) {
            documentService.approve(document, approver, comment);
        }

        return "redirect:/documents/waiting";
    }

    @PostMapping("/{id}/reject")
    public String rejectDocument(@PathVariable Long id,
                                 @RequestParam String comment,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        User approver = userService.findByEmail(userDetails.getUsername());
        Document document = documentService.findById(id);

        if (document != null) {
            documentService.reject(document, approver, comment);
        }

        return "redirect:/documents/waiting";
    }
}