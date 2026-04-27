package com.housekeeping.repository;

import com.housekeeping.entity.Order;
import com.housekeeping.enums.OrderStatus;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class OrderRepository {

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idGenerator.getAndIncrement());
        }
        if (order.getCreateTime() == null) {
            order.setCreateTime(LocalDateTime.now());
        }
        order.setUpdateTime(LocalDateTime.now());
        orders.put(order.getId(), order);
        return order;
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public Optional<Order> findByOrderNo(String orderNo) {
        return orders.values().stream()
                .filter(o -> orderNo.equals(o.getOrderNo()))
                .findFirst();
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> findByStatus(OrderStatus status) {
        return orders.values().stream()
                .filter(o -> status.equals(o.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Order> findByServiceWorkerId(Long serviceWorkerId) {
        return orders.values().stream()
                .filter(o -> serviceWorkerId.equals(o.getServiceWorkerId()))
                .collect(Collectors.toList());
    }

    public List<Order> findByServiceWorkerIdAndStatus(Long serviceWorkerId, OrderStatus status) {
        return orders.values().stream()
                .filter(o -> serviceWorkerId.equals(o.getServiceWorkerId()) 
                        && status.equals(o.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Order> findByUserId(Long userId) {
        return orders.values().stream()
                .filter(o -> userId.equals(o.getUserId()))
                .collect(Collectors.toList());
    }

    public List<Order> findByStatusAndDispatchTimeBefore(OrderStatus status, LocalDateTime time) {
        return orders.values().stream()
                .filter(o -> status.equals(o.getStatus())
                        && o.getDispatchTime() != null
                        && o.getDispatchTime().isBefore(time))
                .collect(Collectors.toList());
    }

    public List<Order> findByServiceWorkerIdAndStatusIn(Long serviceWorkerId, List<OrderStatus> statuses) {
        return orders.values().stream()
                .filter(o -> serviceWorkerId.equals(o.getServiceWorkerId())
                        && statuses.contains(o.getStatus()))
                .collect(Collectors.toList());
    }

    public void deleteById(Long id) {
        orders.remove(id);
    }

    public boolean existsById(Long id) {
        return orders.containsKey(id);
    }
}
