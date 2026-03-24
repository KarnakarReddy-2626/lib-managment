package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private String id;
    private String userId;
    private String username;
    private String bookId;
    private String bookTitle;
    private LocalDate issueDate;
    private LocalDate returnDate;
    private LocalDate dueDate;
    private String status;
    private Double fine;
}
