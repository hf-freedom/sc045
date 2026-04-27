package com.housekeeping.scheduler;

import com.housekeeping.entity.Order;
import com.housekeeping.enums.OrderStatus;
import com.housekeeping.repository.OrderRepository;
import com.housekeeping.service.DispatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DispatchScheduler {

    private final OrderRepository orderRepository;
    private final DispatchService dispatchService;

    @Value("${dispatch.timeout.minutes:15}")
    private int dispatchTimeoutMinutes;

    @Scheduled(fixedRateString = "${scheduler.interval.ms:60000}")
    public void checkAndReDispatch() {
        log.info("定时任务：检查超时未接单的订单...");

        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(dispatchTimeoutMinutes);
        List<Order> pendingOrders = orderRepository.findByStatusAndDispatchTimeBefore(
                OrderStatus.PENDING_ACCEPT, timeoutThreshold);

        if (pendingOrders.isEmpty()) {
            log.debug("没有找到超时未接单的订单");
            return;
        }

        log.info("发现 {} 个超时未接单的订单，开始重新派单...", pendingOrders.size());

        for (Order order : pendingOrders) {
            try {
                log.info("处理超时订单，订单ID: {}, 派单时间: {}", order.getId(), order.getDispatchTime());
                boolean success = dispatchService.reDispatchOrder(order);
                if (success) {
                    log.info("订单 {} 重新派单成功", order.getId());
                } else {
                    log.warn("订单 {} 重新派单失败", order.getId());
                }
            } catch (Exception e) {
                log.error("处理订单 {} 时发生异常: {}", order.getId(), e.getMessage(), e);
            }
        }

        log.info("超时订单处理完成");
    }
}
