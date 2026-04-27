package com.housekeeping.service;

import com.housekeeping.dto.OrderCancelRequest;
import com.housekeeping.dto.OrderConfirmRequest;
import com.housekeeping.dto.OrderReservationRequest;
import com.housekeeping.entity.Order;
import com.housekeeping.entity.ServiceItem;
import com.housekeeping.entity.ServiceWorker;
import com.housekeeping.enums.OrderStatus;
import com.housekeeping.enums.ServiceArea;
import com.housekeeping.exception.BusinessException;
import com.housekeeping.repository.OrderRepository;
import com.housekeeping.repository.ServiceItemRepository;
import com.housekeeping.repository.ServiceWorkerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final ServiceWorkerRepository serviceWorkerRepository;
    private final DispatchService dispatchService;
    private final FeeCalculationService feeCalculationService;
    private final SettlementService settlementService;

    private final AtomicLong orderNoGenerator = new AtomicLong(1);
    private final DateTimeFormatter orderNoFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public Order createOrder(OrderReservationRequest request) {
        log.info("创建订单，服务项目ID: {}", request.getServiceItemId());

        Optional<ServiceItem> serviceItemOpt = serviceItemRepository.findById(request.getServiceItemId());
        if (!serviceItemOpt.isPresent()) {
            throw new BusinessException("服务项目不存在");
        }

        ServiceItem serviceItem = serviceItemOpt.get();
        if (!Boolean.TRUE.equals(serviceItem.getEnabled())) {
            throw new BusinessException("该服务项目暂时不可用");
        }

        ServiceArea area = ServiceArea.fromDescription(request.getArea());
        if (area == null) {
            throw new BusinessException("不支持的服务区域");
        }

        if (request.getServiceTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("服务时间不能早于当前时间");
        }

        Order order = Order.builder()
                .orderNo(generateOrderNo())
                .userId(1L)
                .userName(Optional.ofNullable(request.getUserName()).orElse("默认用户"))
                .userPhone(Optional.ofNullable(request.getUserPhone()).orElse("13800000000"))
                .serviceItemId(serviceItem.getId())
                .serviceItemName(serviceItem.getName())
                .serviceTime(request.getServiceTime())
                .address(request.getAddress())
                .area(area)
                .status(OrderStatus.PENDING_DISPATCH)
                .basePrice(serviceItem.getBasePrice())
                .baseDurationMinutes(serviceItem.getDurationMinutes())
                .overtimePricePerHour(feeCalculationService.getOvertimePricePerHour())
                .remark(request.getRemark())
                .dispatchAttempts(0)
                .createTime(LocalDateTime.now())
                .build();

        order = orderRepository.save(order);
        log.info("订单创建成功，订单号: {}", order.getOrderNo());

        dispatchService.dispatchOrder(order);
        log.info("订单派单完成，订单号: {}", order.getOrderNo());

        return order;
    }

    public Order acceptOrder(Long orderId, Long serviceWorkerId) {
        log.info("服务人员接单，订单ID: {}, 服务人员ID: {}", orderId, serviceWorkerId);

        Order order = getOrderById(orderId);

        if (!OrderStatus.PENDING_ACCEPT.equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许接单");
        }

        if (!serviceWorkerId.equals(order.getServiceWorkerId())) {
            throw new BusinessException("该订单不是派发给您的");
        }

        order.setStatus(OrderStatus.PENDING_ARRIVAL);
        order.setAcceptTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public Order arriveAtService(Long orderId) {
        log.info("服务人员到达，订单ID: {}", orderId);

        Order order = getOrderById(orderId);

        if (!OrderStatus.PENDING_ARRIVAL.equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许上门");
        }

        order.setStatus(OrderStatus.IN_SERVICE);
        order.setArrivalTime(LocalDateTime.now());
        order.setServiceStartTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public Order completeService(Long orderId, OrderConfirmRequest request) {
        log.info("服务完成确认，订单ID: {}", orderId);

        Order order = getOrderById(orderId);

        if (!OrderStatus.IN_SERVICE.equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许完成");
        }

        order.setActualDurationMinutes(request.getActualDurationMinutes());
        order.setServiceEndTime(LocalDateTime.now());
        order.setRating(request.getRating());
        order.setComment(request.getComment());

        feeCalculationService.updateOrderAmounts(order);
        order.setStatus(OrderStatus.PENDING_CONFIRM);
        order.setUpdateTime(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public Order confirmOrder(Long orderId) {
        log.info("用户确认订单，订单ID: {}", orderId);

        Order order = getOrderById(orderId);

        if (!OrderStatus.PENDING_CONFIRM.equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许确认");
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setUpdateTime(LocalDateTime.now());

        order = orderRepository.save(order);

        Optional<ServiceWorker> workerOpt = serviceWorkerRepository.findById(order.getServiceWorkerId());
        if (workerOpt.isPresent()) {
            ServiceWorker worker = workerOpt.get();
            if (order.getRating() != null) {
                int totalOrders = worker.getTotalOrders() + 1;
                BigDecimal currentRating = worker.getRating() != null ? worker.getRating() : BigDecimal.ZERO;
                BigDecimal newRating = currentRating.multiply(BigDecimal.valueOf(worker.getTotalOrders()))
                        .add(BigDecimal.valueOf(order.getRating()))
                        .divide(BigDecimal.valueOf(totalOrders), 2, BigDecimal.ROUND_HALF_UP);
                worker.setRating(newRating);
                worker.setTotalOrders(totalOrders);
            }
            worker.setCurrentTaskCount(Math.max(0, worker.getCurrentTaskCount() - 1));
            serviceWorkerRepository.save(worker);
        }

        if (order.getRating() != null && order.getRating() <= 2) {
            log.warn("订单收到差评，订单ID: {}, 评分: {}", orderId, order.getRating());
        }

        settlementService.createSettlementForOrder(order);

        return order;
    }

    public Order cancelOrder(Long orderId, OrderCancelRequest request) {
        log.info("取消订单，订单ID: {}", orderId);

        Order order = getOrderById(orderId);

        if (OrderStatus.COMPLETED.equals(order.getStatus())
                || OrderStatus.CANCELLED.equals(order.getStatus())) {
            throw new BusinessException("订单已完成或已取消");
        }

        if (OrderStatus.IN_SERVICE.equals(order.getStatus())) {
            throw new BusinessException("服务已开始，无法取消");
        }

        BigDecimal penalty = feeCalculationService.calculatePenalty(order);
        order.setPenaltyAmount(penalty);
        order.setStatus(OrderStatus.CANCELLED);
        order.setRemark(Optional.ofNullable(request.getReason()).orElse("用户取消订单"));
        order.setUpdateTime(LocalDateTime.now());

        if (order.getServiceWorkerId() != null) {
            Optional<ServiceWorker> workerOpt = serviceWorkerRepository.findById(order.getServiceWorkerId());
            if (workerOpt.isPresent()) {
                ServiceWorker worker = workerOpt.get();
                worker.setCurrentTaskCount(Math.max(0, worker.getCurrentTaskCount() - 1));
                serviceWorkerRepository.save(worker);
            }
        }

        return orderRepository.save(order);
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
    }

    public Optional<Order> findByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public List<Order> getOrdersByServiceWorkerId(Long serviceWorkerId) {
        return orderRepository.findByServiceWorkerId(serviceWorkerId);
    }

    public List<Order> getOrdersByServiceWorkerIdAndStatus(Long serviceWorkerId, OrderStatus status) {
        return orderRepository.findByServiceWorkerIdAndStatus(serviceWorkerId, status);
    }

    private String generateOrderNo() {
        String datePart = LocalDateTime.now().format(orderNoFormatter);
        long sequence = orderNoGenerator.getAndIncrement();
        return "HK" + datePart + String.format("%04d", sequence % 10000);
    }
}
