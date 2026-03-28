package com.diplom.documentflow.repository;

import com.diplom.documentflow.model.Document;
import com.diplom.documentflow.model.DocumentStatus;
import com.diplom.documentflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByAuthor(User author);
    List<Document> findByCurrentApprover(User currentApprover);
    List<Document> findByStatus(DocumentStatus status);
}