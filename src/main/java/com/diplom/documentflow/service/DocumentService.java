package com.diplom.documentflow.service;

import com.diplom.documentflow.model.Document;
import com.diplom.documentflow.model.DocumentStatus;
import com.diplom.documentflow.model.User;
import com.diplom.documentflow.repository.DocumentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final RoutingService routingService;
    private final HistoryService historyService;

    public DocumentService(DocumentRepository documentRepository,
                           RoutingService routingService,
                           HistoryService historyService) {
        this.documentRepository = documentRepository;
        this.routingService = routingService;
        this.historyService = historyService;
    }

    public Document save(Document document, User author) {
        document.setAuthor(author);
        document.setStatus(DocumentStatus.CREATED);
        Document saved = documentRepository.save(document);
        historyService.addHistory(saved, author, "CREATED", "Документ создан");
        return saved;
    }

    public void sendForApproval(Document document) {
        routingService.assignApprover(document);
        documentRepository.save(document);
        historyService.addHistory(document, document.getAuthor(), "SENT_FOR_APPROVAL",
                "Отправлен на согласование");
    }

    public boolean approve(Document document, User approver, String comment) {
        boolean result = routingService.approve(document, approver, comment);
        if (result) {
            documentRepository.save(document);
            historyService.addHistory(document, approver, "APPROVED", comment);
        }
        return result;
    }

    public boolean reject(Document document, User approver, String comment) {
        boolean result = routingService.reject(document, approver, comment);
        if (result) {
            documentRepository.save(document);
            historyService.addHistory(document, approver, "REJECTED", comment);
        }
        return result;
    }

    public List<Document> findByAuthor(User author) {
        return documentRepository.findByAuthor(author);
    }

    public List<Document> findByCurrentApprover(User approver) {
        return documentRepository.findByCurrentApprover(approver);
    }

    public Document findById(Long id) {
        return documentRepository.findById(id).orElse(null);
    }

    public List<Document> findAll() {
        return documentRepository.findAll();
    }
}