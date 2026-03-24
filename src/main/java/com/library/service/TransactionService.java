package com.library.service;

import com.library.dto.TransactionDTO;
import com.library.entity.Book;
import com.library.entity.Transaction;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.TransactionRepository;
import com.library.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    private static final int DEFAULT_ISSUE_DAYS = 14;
    private static final double FINE_PER_DAY = 10.0;

    public TransactionDTO issueBook(String userId, String bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (book.getAvailableQuantity() <= 0) {
            throw new RuntimeException("Book not available");
        }

        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setBookId(bookId);
        transaction.setIssueDate(LocalDate.now());
        transaction.setDueDate(LocalDate.now().plusDays(DEFAULT_ISSUE_DAYS));
        transaction.setStatus(Transaction.TransactionStatus.ISSUED);
        transaction.setFine(0.0);

        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookRepository.save(book);

        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToDTO(savedTransaction, user, book);
    }

    public TransactionDTO returnBook(String userId, String transactionId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!transaction.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        if (!transaction.getStatus().equals(Transaction.TransactionStatus.ISSUED)) {
            throw new RuntimeException("Book already returned");
        }

        LocalDate today = LocalDate.now();
        transaction.setReturnDate(today);

        double fine = 0;
        if (today.isAfter(transaction.getDueDate())) {
            long daysLate = today.toEpochDay() - transaction.getDueDate().toEpochDay();
            fine = daysLate * FINE_PER_DAY;
            transaction.setStatus(Transaction.TransactionStatus.OVERDUE);
        } else {
            transaction.setStatus(Transaction.TransactionStatus.RETURNED);
        }

        transaction.setFine(fine);

        Book book = bookRepository.findById(transaction.getBookId())
                .orElseThrow(() -> new RuntimeException("Book not found"));
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        bookRepository.save(book);

        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToDTO(savedTransaction, user, book);
    }

    public List<TransactionDTO> getUserTransactions(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findByUserIdOrderByIssueDateDesc(userId).stream()
                .map(trans -> {
                    Book book = bookRepository.findById(trans.getBookId()).orElse(null);
                    return convertToDTO(trans, user, book);
                })
                .collect(Collectors.toList());
    }

    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(trans -> {
                    User user = userRepository.findById(trans.getUserId()).orElse(null);
                    Book book = bookRepository.findById(trans.getBookId()).orElse(null);
                    return convertToDTO(trans, user, book);
                })
                .collect(Collectors.toList());
    }

    public TransactionDTO getTransactionById(String id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        User user = userRepository.findById(transaction.getUserId()).orElse(null);
        Book book = bookRepository.findById(transaction.getBookId()).orElse(null);
        return convertToDTO(transaction, user, book);
    }

    private TransactionDTO convertToDTO(Transaction transaction, User user, Book book) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setUserId(transaction.getUserId());
        dto.setUsername(user != null ? user.getUsername() : "Unknown");
        dto.setBookId(transaction.getBookId());
        dto.setBookTitle(book != null ? book.getTitle() : "Unknown");
        dto.setIssueDate(transaction.getIssueDate());
        dto.setReturnDate(transaction.getReturnDate());
        dto.setDueDate(transaction.getDueDate());
        dto.setStatus(transaction.getStatus().toString());
        dto.setFine(transaction.getFine());
        return dto;
    }
}
