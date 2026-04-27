package com.housekeeping.controller;

import com.housekeeping.dto.OrderCancelRequest;
import com.housekeeping.dto.OrderConfirmRequest;
import com.housekeeping.dto.OrderReservationRequest;
import com.housekeeping.entity.Order;
import com.housekeeping.enums.OrderStatus;
import com.housekeeping.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/reserve")
    public ResponseEntity<Map<String, Object>> reserveOrder(@Valid @RequestBody OrderReservationRequest request) {
        Order order = orderService.createOrder(request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", order);
        result.put("message", "预约成功");
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", orders);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", order);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getOrdersByStatus(@PathVariable String status) {
        OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
        List<Order> orders = orderService.getOrdersByStatus(orderStatus);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", orders);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/worker/{workerId}")
    public ResponseEntity<Map<String, Object>> getOrdersByWorker(@PathVariable Long workerId) {
        List<Order> orders = orderService.getOrdersByServiceWorkerId(workerId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", orders);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/worker/{workerId}/status/{status}")
    public ResponseEntity<Map<String, Object>> getOrdersByWorkerAndStatus(@PathVariable Long workerId, @PathVariable String status) {
        OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
        List<Order> orders = orderService.getOrdersByServiceWorkerIdAndStatus(workerId, orderStatus);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", orders);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<Map<String, Object>> acceptOrder(@PathVariable Long id, @RequestParam Long workerId) {
        Order order = orderService.acceptOrder(id, workerId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", order);
        result.put("message", "接单成功");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/arrive")
    public ResponseEntity<Map<String, Object>> arriveAtService(@PathVariable Long id) {
        Order order = orderService.arriveAtService(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", order);
        result.put("message", "已确认上门");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> completeService(@PathVariable Long id, @Valid @RequestBody OrderConfirmRequest request) {
        Order order = orderService.completeService(id, request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", order);
        result.put("message", "服务完成");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<Map<String, Object>> confirmOrder(@PathVariable Long id) {
        Order order = orderService.confirmOrder(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", order);
        result.put("message", "订单确认完成");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(@PathVariable Long id, @RequestBody(required = false) OrderCancelRequest request) {
        if (request == null) {
            request = new OrderCancelRequest();
        }
        Order order = orderService.cancelOrder(id, request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", order);
        result.put("message", "订单已取消");
        return ResponseEntity.ok(result);
    }
}
