package com.diplom.documentflow.service;

import com.diplom.documentflow.model.Document;
import com.diplom.documentflow.model.History;
import com.diplom.documentflow.model.User;
import com.diplom.documentflow.repository.HistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoryService {

    private final HistoryRepository historyRepository;

    public HistoryService(HistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public void addHistory(Document document, User user, String action, String comment) {
        History history = new History();
        history.setDocument(document);
        history.setUser(user);
        history.setAction(action);
        history.setComment(comment);
        historyRepository.save(history);
    }

    public List<History> getHistoryByDocument(Document document) {
        return historyRepository.findByDocumentOrderByCreatedAtDesc(document);
    }
}