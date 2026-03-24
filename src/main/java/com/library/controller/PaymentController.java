package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.entity.Payment;
import com.library.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/initiate")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse> initiatePayment(@RequestParam String transactionId,
                                                       @RequestParam String paymentMethod,
                                                       @RequestHeader("X-User-Id") String userId) {
        try {
            Payment.PaymentMethod method = Payment.PaymentMethod.valueOf(paymentMethod.toUpperCase());
            Payment payment = paymentService.initiatePayment(userId, transactionId, method);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse("Payment initiated successfully", payment, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @PostMapping("/process/{paymentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse> processPayment(@PathVariable String paymentId,
                                                      @RequestBody Map<String, String> request) {
        try {
            String transactionId = request.get("transactionId");
            Payment payment = paymentService.processPayment(paymentId, transactionId);
            return ResponseEntity.ok(new ApiResponse("Payment processed successfully", payment, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getUserPayments(@PathVariable Long userId) {
        try {
            List<Payment> payments = paymentService.getUserPayments(userId);
            return ResponseEntity.ok(new ApiResponse("Payments retrieved successfully", payments, true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse> getPaymentById(@PathVariable Long paymentId) {
        try {
            return paymentService.getPaymentById(paymentId)
                    .map(payment -> ResponseEntity.ok(new ApiResponse("Payment retrieved successfully", payment, true)))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ApiResponse("Payment not found", false)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }

    @PostMapping("/refund/{paymentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> refundPayment(@PathVariable Long paymentId) {
        try {
            paymentService.refundPayment(paymentId);
            return ResponseEntity.ok(new ApiResponse("Payment refunded successfully", true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), false));
        }
    }
}
