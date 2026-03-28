package com.diplom.documentflow.service;

import com.diplom.documentflow.model.Document;
import com.diplom.documentflow.model.DocumentStatus;
import com.diplom.documentflow.model.Role;
import com.diplom.documentflow.model.User;
import com.diplom.documentflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoutingService {

    private final UserRepository userRepository;

    public RoutingService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void assignApprover(Document document) {
        List<User> approvers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.APPROVER)
                .toList();

        if (approvers.isEmpty()) {
            return;
        }

        document.setCurrentApprover(approvers.get(0));
        document.setStatus(DocumentStatus.UNDER_CONSIDERATION);
    }

    public boolean approve(Document document, User approver, String comment) {
        if (document.getCurrentApprover() == null || !document.getCurrentApprover().getId().equals(approver.getId())) {
            return false;
        }
        document.setStatus(DocumentStatus.APPROVED);
        document.setCurrentApprover(null);
        return true;
    }

    public boolean reject(Document document, User approver, String comment) {
        if (document.getCurrentApprover() == null || !document.getCurrentApprover().getId().equals(approver.getId())) {
            return false;
        }
        document.setStatus(DocumentStatus.REJECTED);
        document.setCurrentApprover(null);
        return true;
    }
}