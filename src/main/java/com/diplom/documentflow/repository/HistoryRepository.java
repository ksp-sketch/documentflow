package com.diplom.documentflow.repository;

import com.diplom.documentflow.model.History;
import com.diplom.documentflow.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoryRepository extends JpaRepository<History, Long> {
    List<History> findByDocumentOrderByCreatedAtDesc(Document document);
}