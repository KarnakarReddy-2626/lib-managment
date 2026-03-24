package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.TransactionDTO;
import com.library.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:3000")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping("/issue/{bookId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse> issueBook(@PathVariable String bookId,
                                                 @RequestHeader("X-User-Id") String userId) {
        try {
            TransactionDTO transaction = transactionService.issueBook(userId, bookId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse("Book issued successfully", transaction, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @PostMapping("/return/{transactionId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse> returnBook(@PathVariable String transactionId,
                                                  @RequestHeader("X-User-Id") String userId) {
        try {
            TransactionDTO transaction = transactionService.returnBook(userId, transactionId);
            return ResponseEntity.ok(new ApiResponse("Book returned successfully", transaction, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getUserTransactions(@PathVariable Long userId) {
        try {
            List<TransactionDTO> transactions = transactionService.getUserTransactions(userId);
            return ResponseEntity.ok(new ApiResponse("Transactions retrieved successfully", transactions, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllTransactions() {
        try {
            List<TransactionDTO> transactions = transactionService.getAllTransactions();
            return ResponseEntity.ok(new ApiResponse("Transactions retrieved successfully", transactions, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTransactionById(@PathVariable Long id) {
        try {
            TransactionDTO transaction = transactionService.getTransactionById(id);
            return ResponseEntity.ok(new ApiResponse("Transaction retrieved successfully", transaction, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }
}
