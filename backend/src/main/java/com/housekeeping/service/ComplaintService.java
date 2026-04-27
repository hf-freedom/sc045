package com.housekeeping.service;

import com.housekeeping.dto.ComplaintHandleRequest;
import com.housekeeping.dto.ComplaintRequest;
import com.housekeeping.entity.Complaint;
import com.housekeeping.entity.Order;
import com.housekeeping.entity.ServiceWorker;
import com.housekeeping.enums.ComplaintStatus;
import com.housekeeping.enums.OrderStatus;
import com.housekeeping.exception.BusinessException;
import com.housekeeping.repository.ComplaintRepository;
import com.housekeeping.repository.OrderRepository;
import com.housekeeping.repository.ServiceWorkerRepository;
import com.housekeeping.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final OrderRepository orderRepository;
    private final ServiceWorkerRepository serviceWorkerRepository;
    private final SettlementRepository settlementRepository;

    public Complaint createComplaint(ComplaintRequest request) {
        log.info("创建投诉，订单ID: {}", request.getOrderId());

        Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
        if (!orderOpt.isPresent()) {
            throw new BusinessException("订单不存在");
        }

        Order order = orderOpt.get();

        if (!OrderStatus.COMPLETED.equals(order.getStatus())
                && !OrderStatus.IN_SERVICE.equals(order.getStatus())
                && !OrderStatus.PENDING_CONFIRM.equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许投诉");
        }

        List<Complaint> existingComplaints = complaintRepository.findByOrderId(order.getId());
        if (!existingComplaints.isEmpty()) {
            for (Complaint c : existingComplaints) {
                if (ComplaintStatus.PENDING.equals(c.getStatus())
                        || ComplaintStatus.UNDER_REVIEW.equals(c.getStatus())) {
                    throw new BusinessException("该订单已有处理中的投诉");
                }
            }
        }

        Complaint complaint = Complaint.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .userId(order.getUserId())
                .userName(Optional.ofNullable(request.getUserName()).orElse(order.getUserName()))
                .serviceWorkerId(order.getServiceWorkerId())
                .serviceWorkerName(order.getServiceWorkerName())
                .type(request.getType())
                .content(request.getContent())
                .status(ComplaintStatus.PENDING)
                .createTime(LocalDateTime.now())
                .build();

        complaint = complaintRepository.save(complaint);

        order.setStatus(OrderStatus.DISPUTE);
        order.setUpdateTime(LocalDateTime.now());
        orderRepository.save(order);

        log.info("投诉创建成功，投诉ID: {}", complaint.getId());
        return complaint;
    }

    public Complaint handleComplaint(Long complaintId, ComplaintHandleRequest request) {
        log.info("处理投诉，投诉ID: {}", complaintId);

        Complaint complaint = getComplaintById(complaintId);

        if (ComplaintStatus.RESOLVED.equals(complaint.getStatus())
                || ComplaintStatus.REJECTED.equals(complaint.getStatus())) {
            throw new BusinessException("该投诉已处理完成");
        }

        Optional<Order> orderOpt = orderRepository.findById(complaint.getOrderId());
        if (!orderOpt.isPresent()) {
            throw new BusinessException("关联订单不存在");
        }

        Order order = orderOpt.get();

        complaint.setHandleResult(request.getHandleResult());
        complaint.setHandlerName(request.getHandlerName());
        complaint.setRefundRequired(request.getRefundRequired());
        complaint.setRefundAmount(request.getRefundAmount());
        complaint.setWorkerPenalty(request.getWorkerPenalty());
        complaint.setPenaltyAmount(request.getPenaltyAmount());
        complaint.setRemark(request.getRemark());
        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaint.setHandleTime(LocalDateTime.now());

        if (Boolean.TRUE.equals(request.getRefundRequired()) && request.getRefundAmount() != null) {
            BigDecimal currentRefund = Optional.ofNullable(order.getRefundAmount()).orElse(BigDecimal.ZERO);
            order.setRefundAmount(currentRefund.add(request.getRefundAmount()));
        }

        if (Boolean.TRUE.equals(request.getWorkerPenalty()) && complaint.getServiceWorkerId() != null) {
            Optional<ServiceWorker> workerOpt = serviceWorkerRepository.findById(complaint.getServiceWorkerId());
            if (workerOpt.isPresent()) {
                ServiceWorker worker = workerOpt.get();
                worker.setComplaintCount(worker.getComplaintCount() + 1);
                worker.setRating(worker.getRating().subtract(new BigDecimal("0.2")).max(BigDecimal.ONE));
                serviceWorkerRepository.save(worker);
            }
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setUpdateTime(LocalDateTime.now());
        orderRepository.save(order);

        return complaintRepository.save(complaint);
    }

    public Complaint rejectComplaint(Long complaintId, String reason) {
        log.info("驳回投诉，投诉ID: {}", complaintId);

        Complaint complaint = getComplaintById(complaintId);

        if (ComplaintStatus.RESOLVED.equals(complaint.getStatus())
                || ComplaintStatus.REJECTED.equals(complaint.getStatus())) {
            throw new BusinessException("该投诉已处理完成");
        }

        Optional<Order> orderOpt = orderRepository.findById(complaint.getOrderId());
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(OrderStatus.COMPLETED);
            order.setUpdateTime(LocalDateTime.now());
            orderRepository.save(order);
        }

        complaint.setStatus(ComplaintStatus.REJECTED);
        complaint.setHandleResult("投诉驳回：" + reason);
        complaint.setHandleTime(LocalDateTime.now());

        return complaintRepository.save(complaint);
    }

    public Complaint getComplaintById(Long complaintId) {
        return complaintRepository.findById(complaintId)
                .orElseThrow(() -> new BusinessException("投诉不存在"));
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    public List<Complaint> getComplaintsByStatus(ComplaintStatus status) {
        return complaintRepository.findByStatus(status);
    }

    public List<Complaint> getComplaintsByOrderId(Long orderId) {
        return complaintRepository.findByOrderId(orderId);
    }

    public List<Complaint> getComplaintsByServiceWorkerId(Long serviceWorkerId) {
        return complaintRepository.findByServiceWorkerId(serviceWorkerId);
    }
}
