package com.housekeeping.controller;

import com.housekeeping.enums.OrderStatus;
import com.housekeeping.repository.OrderRepository;
import com.housekeeping.repository.ServiceItemRepository;
import com.housekeeping.repository.ServiceWorkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final OrderRepository orderRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final ServiceWorkerRepository serviceWorkerRepository;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalOrders", orderRepository.findAll().size());
        stats.put("pendingDispatch", orderRepository.findByStatus(OrderStatus.PENDING_DISPATCH).size());
        stats.put("pendingAccept", orderRepository.findByStatus(OrderStatus.PENDING_ACCEPT).size());
        stats.put("pendingArrival", orderRepository.findByStatus(OrderStatus.PENDING_ARRIVAL).size());
        stats.put("inService", orderRepository.findByStatus(OrderStatus.IN_SERVICE).size());
        stats.put("pendingConfirm", orderRepository.findByStatus(OrderStatus.PENDING_CONFIRM).size());
        stats.put("completed", orderRepository.findByStatus(OrderStatus.COMPLETED).size());
        stats.put("cancelled", orderRepository.findByStatus(OrderStatus.CANCELLED).size());
        stats.put("dispute", orderRepository.findByStatus(OrderStatus.DISPUTE).size());

        stats.put("totalServiceItems", serviceItemRepository.findAll().size());
        stats.put("activeServiceWorkers", serviceWorkerRepository.findByActive(true).size());

        BigDecimal totalAmount = orderRepository.findAll().stream()
                .map(order -> order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalAmount", totalAmount);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
}
