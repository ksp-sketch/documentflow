package com.diplom.documentflow.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
public class History {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;
    private String comment;

    @ManyToOne
    private User user;

    @ManyToOne
    private Document document;

    @CreationTimestamp
    private LocalDateTime createdAt;
}