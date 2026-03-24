package com.library.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    private String id;

    private String userId;

    private String bookId;

    private LocalDate issueDate;

    private LocalDate returnDate;

    private LocalDate dueDate;

    private TransactionStatus status;

    private Double fine = 0.0;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    private List<String> paymentIds;

    public enum TransactionStatus {
        ISSUED, RETURNED, OVERDUE
    }
}

