
package com.example.orders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger log =
            LoggerFactory.getLogger(OrderController.class);

    private final List<OrderDto> orders =
            new CopyOnWriteArrayList<>();

    private final AtomicLong sequence =
            new AtomicLong(1000);

    private final WebClient webClient;

    public OrderController(WebClient.Builder webClientBuilder) {

        this.webClient = webClientBuilder
                .baseUrl("http://payment-service")
                .build();
    }

    @GetMapping
    public List<OrderDto> list() {

        log.info("Fetching all orders. Total orders: {}", orders.size());

        return List.copyOf(orders);
    }

    @PostMapping
    public OrderDto create(@RequestBody CreateOrderRequest request) {
        if (request == null
                || request.customerName() == null
                || request.customerName().isBlank()
                || request.amount() == null
                || request.amount().signum() <= 0) {

            log.warn("Invalid order creation request");

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "customerName and a positive amount are required"
            );
        }

        String customerName = request.customerName().trim();

        log.info("Creating order for customer: {}", customerName);

        Map<?, ?> payment;

        try {

            log.info("Calling Payment Service for customer: {}", customerName);

            payment = webClient.post()
                    .uri("/api/payments")
                    .bodyValue(Map.of(
                            "customerName", customerName,
                            "amount", request.amount()
                    ))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (payment == null) {
                throw new IllegalStateException(
                        "Payment Service returned an empty response"
                );
            }

        } catch (Exception ex) {

            log.error("Payment processing failed for customer: {}",
                    customerName, ex);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment Service is currently unavailable"
            );
        }
        Object status = payment.get("status");

        String paymentStatus = status == null
                ? "UNKNOWN"
                : status.toString();

        OrderDto order = new OrderDto(
                sequence.incrementAndGet(),
                customerName,
                request.amount(),
                "CREATED",
                paymentStatus,
                Instant.now().toString()
        );

        orders.add(0, order);

        log.info(
                "Order created successfully. Order ID: {}, Payment Status: {}",
                order.id(),
                paymentStatus
        );

        return order;
    }

    @GetMapping("/instance")
    public Map<String, String> instance() {

        String hostname = System.getenv().getOrDefault(
                "HOSTNAME",
                "local-instance"
        );

        log.info("Order request handled by instance: {}", hostname);

        return Map.of(
                "service", "order-service",
                "instance", hostname,
                "status", "UP"
        );
    }

    public record CreateOrderRequest(
            String customerName,
            BigDecimal amount
    ) {}

    public record OrderDto(
            long id,
            String customerName,
            BigDecimal amount,
            String status,
            String paymentStatus,
            String createdAt
    ) {}
}
