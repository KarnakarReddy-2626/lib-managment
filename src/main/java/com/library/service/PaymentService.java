package com.library.service;

import com.library.entity.Payment;
import com.library.entity.Transaction;
import com.library.entity.User;
import com.library.repository.PaymentRepository;
import com.library.repository.TransactionRepository;
import com.library.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public Payment initiatePayment(String userId, String transactionId, Payment.PaymentMethod paymentMethod) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!transaction.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setTransactionId(transactionId);
        payment.setAmount(transaction.getFine());
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(Payment.PaymentStatus.PENDING);
        payment.setDescription("Fine payment for book transaction");

        return paymentRepository.save(payment);
    }

    public Payment processPayment(String paymentId, String transactionRef) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (Math.random() < 0.9) {
            payment.setStatus(Payment.PaymentStatus.COMPLETED);
            payment.setTransactionRef("TXN_" + transactionRef + "_" + System.currentTimeMillis());
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
        }

        return paymentRepository.save(payment);
    }

    public List<Payment> getUserPayments(String userId) {
        return paymentRepository.findByUserId(userId);
    }

    public List<Payment> getTransactionPayments(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId);
    }

    public Optional<Payment> getPaymentById(String id) {
        return paymentRepository.findById(id);
    }

    public void refundPayment(String paymentId) {
        Optional<Payment> payment = paymentRepository.findById(paymentId);
        if (payment.isPresent()) {
            payment.get().setStatus(Payment.PaymentStatus.REFUNDED);
            paymentRepository.save(payment.get());
        }
    }
}
