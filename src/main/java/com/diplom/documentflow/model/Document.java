package com.diplom.documentflow.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String type;

    @Column(columnDefinition = "TEXT")
    private String formData;

    private String department;
    private LocalDateTime deadline;

    private String filePath;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;

    @ManyToOne
    @JoinColumn(name = "current_approver_id")
    private User currentApprover;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL)
    private List<History> historyList;

    @CreationTimestamp
    private LocalDateTime createdAt;
}