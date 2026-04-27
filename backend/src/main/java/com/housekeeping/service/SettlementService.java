package com.housekeeping.service;

import com.housekeeping.entity.Order;
import com.housekeeping.entity.Settlement;
import com.housekeeping.entity.ServiceWorker;
import com.housekeeping.enums.OrderStatus;
import com.housekeeping.enums.SettlementStatus;
import com.housekeeping.exception.BusinessException;
import com.housekeeping.repository.OrderRepository;
import com.housekeeping.repository.SettlementRepository;
import com.housekeeping.repository.ServiceWorkerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final OrderRepository orderRepository;
    private final ServiceWorkerRepository serviceWorkerRepository;
    private final FeeCalculationService feeCalculationService;

    private final AtomicLong settlementNoGenerator = new AtomicLong(1);
    private final DateTimeFormatter settlementNoFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    public Settlement createSettlementForOrder(Order order) {
        log.info("为订单创建结算单，订单ID: {}", order.getId());

        if (order.getServiceWorkerId() == null) {
            log.warn("订单没有服务人员，无法创建结算单，订单ID: {}", order.getId());
            return null;
        }

        Optional<ServiceWorker> workerOpt = serviceWorkerRepository.findById(order.getServiceWorkerId());
        if (!workerOpt.isPresent()) {
            log.warn("服务人员不存在，无法创建结算单，订单ID: {}", order.getId());
            return null;
        }

        ServiceWorker worker = workerOpt.get();

        BigDecimal baseAmount = Optional.ofNullable(order.getBasePrice()).orElse(BigDecimal.ZERO);
        BigDecimal overtimeAmount = feeCalculationService.calculateOvertimeAmount(order);
        BigDecimal deductionAmount = BigDecimal.ZERO;

        if (order.getPenaltyAmount() != null && order.getPenaltyAmount().compareTo(BigDecimal.ZERO) > 0) {
            deductionAmount = deductionAmount.add(order.getPenaltyAmount());
        }

        BigDecimal totalAmount = baseAmount.add(overtimeAmount).subtract(deductionAmount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        Settlement settlement = Settlement.builder()
                .settlementNo(generateSettlementNo())
                .serviceWorkerId(worker.getId())
                .serviceWorkerName(worker.getName())
                .orderIds(Collections.singletonList(order.getId()))
                .orderCount(1)
                .baseAmount(baseAmount)
                .overtimeAmount(overtimeAmount)
                .deductionAmount(deductionAmount)
                .totalAmount(totalAmount)
                .status(SettlementStatus.PENDING)
                .startDate(order.getServiceTime())
                .endDate(order.getServiceTime())
                .createTime(LocalDateTime.now())
                .build();

        settlement = settlementRepository.save(settlement);
        log.info("结算单创建成功，结算单号: {}", settlement.getSettlementNo());

        return settlement;
    }

    public Settlement settle(Long settlementId) {
        log.info("结算，结算单ID: {}", settlementId);

        Settlement settlement = getSettlementById(settlementId);

        if (!SettlementStatus.PENDING.equals(settlement.getStatus())) {
            throw new BusinessException("结算单状态不允许结算");
        }

        settlement.setStatus(SettlementStatus.SETTLED);
        settlement.setSettleTime(LocalDateTime.now());

        return settlementRepository.save(settlement);
    }

    public Settlement adjustSettlement(Long settlementId, BigDecimal adjustmentAmount, String reason) {
        log.info("调整结算单，结算单ID: {}, 调整金额: {}", settlementId, adjustmentAmount);

        Settlement settlement = getSettlementById(settlementId);

        if (SettlementStatus.CANCELLED.equals(settlement.getStatus())) {
            throw new BusinessException("结算单已取消，无法调整");
        }

        if (adjustmentAmount.compareTo(BigDecimal.ZERO) > 0) {
            settlement.setDeductionAmount(settlement.getDeductionAmount().add(adjustmentAmount));
        } else {
            settlement.setBaseAmount(settlement.getBaseAmount().add(adjustmentAmount.abs()));
        }

        settlement.setTotalAmount(settlement.getBaseAmount()
                .add(settlement.getOvertimeAmount())
                .subtract(settlement.getDeductionAmount()));

        if (settlement.getTotalAmount().compareTo(BigDecimal.ZERO) < 0) {
            settlement.setTotalAmount(BigDecimal.ZERO);
        }

        settlement.setStatus(SettlementStatus.ADJUSTED);
        settlement.setRemark(Optional.ofNullable(settlement.getRemark()).orElse("") + " 调整原因：" + reason);

        return settlementRepository.save(settlement);
    }

    public Settlement cancelSettlement(Long settlementId, String reason) {
        log.info("取消结算单，结算单ID: {}", settlementId);

        Settlement settlement = getSettlementById(settlementId);

        if (SettlementStatus.SETTLED.equals(settlement.getStatus())) {
            throw new BusinessException("结算单已结算，无法取消");
        }

        settlement.setStatus(SettlementStatus.CANCELLED);
        settlement.setRemark("取消原因：" + reason);

        return settlementRepository.save(settlement);
    }

    public Settlement getSettlementById(Long settlementId) {
        return settlementRepository.findById(settlementId)
                .orElseThrow(() -> new BusinessException("结算单不存在"));
    }

    public List<Settlement> getAllSettlements() {
        return settlementRepository.findAll();
    }

    public List<Settlement> getSettlementsByServiceWorkerId(Long serviceWorkerId) {
        return settlementRepository.findByServiceWorkerId(serviceWorkerId);
    }

    public List<Settlement> getSettlementsByStatus(SettlementStatus status) {
        return settlementRepository.findByStatus(status);
    }

    private String generateSettlementNo() {
        String datePart = LocalDateTime.now().format(settlementNoFormatter);
        long sequence = settlementNoGenerator.getAndIncrement();
        return "ST" + datePart + String.format("%06d", sequence);
    }
}
