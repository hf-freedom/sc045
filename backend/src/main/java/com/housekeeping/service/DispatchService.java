package com.housekeeping.service;

import com.housekeeping.entity.Order;
import com.housekeeping.entity.ServiceItem;
import com.housekeeping.entity.ServiceWorker;
import com.housekeeping.entity.TimeSlot;
import com.housekeeping.enums.OrderStatus;
import com.housekeeping.enums.ServiceArea;
import com.housekeeping.enums.SkillType;
import com.housekeeping.exception.BusinessException;
import com.housekeeping.repository.OrderRepository;
import com.housekeeping.repository.ServiceItemRepository;
import com.housekeeping.repository.ServiceWorkerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchService {

    private final ServiceWorkerRepository serviceWorkerRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final OrderRepository orderRepository;

    public ServiceWorker dispatchOrder(Order order) {
        log.info("开始派单，订单ID: {}", order.getId());

        Optional<ServiceItem> serviceItemOpt = serviceItemRepository.findById(order.getServiceItemId());
        if (!serviceItemOpt.isPresent()) {
            throw new BusinessException("服务项目不存在");
        }

        ServiceItem serviceItem = serviceItemOpt.get();
        List<SkillType> requiredSkills = serviceItem.getRequiredSkills();
        ServiceArea area = order.getArea();
        LocalDateTime serviceTime = order.getServiceTime();

        log.info("派单参数：服务项目={}, 所需技能={}, 区域={}, 服务时间={}", 
                serviceItem.getName(), requiredSkills, area, serviceTime);

        List<ServiceWorker> allWorkers = serviceWorkerRepository.findByActive(true);
        log.info("所有活跃服务人员数量: {}", allWorkers.size());
        for (ServiceWorker w : allWorkers) {
            log.info("服务人员：{}，技能：{}，区域：{}，当前任务：{}", 
                    w.getName(), w.getSkills(), w.getServiceAreas(), w.getCurrentTaskCount());
        }

        List<ServiceWorker> candidates = findCandidates(requiredSkills, area);
        log.info("技能和区域匹配的候选人数: {}", candidates.size());

        candidates = filterByAvailableTime(candidates, serviceTime, serviceItem.getDurationMinutes());
        log.info("时间匹配的候选人数: {}", candidates.size());

        if (candidates.isEmpty()) {
            log.warn("没有找到合适的服务人员，订单ID: {}", order.getId());
            throw new BusinessException("暂无可用服务人员，请稍后重试");
        }

        candidates = sortCandidates(candidates);

        ServiceWorker selectedWorker = candidates.get(0);
        log.info("派单成功，订单ID: {}, 服务人员: {}", order.getId(), selectedWorker.getName());

        order.setServiceWorkerId(selectedWorker.getId());
        order.setServiceWorkerName(selectedWorker.getName());
        order.setServiceWorkerPhone(selectedWorker.getPhone());
        order.setDispatchTime(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING_ACCEPT);
        order.setDispatchAttempts(Optional.ofNullable(order.getDispatchAttempts()).orElse(0) + 1);

        selectedWorker.setCurrentTaskCount(selectedWorker.getCurrentTaskCount() + 1);
        serviceWorkerRepository.save(selectedWorker);
        orderRepository.save(order);

        return selectedWorker;
    }

    private List<ServiceWorker> findCandidates(List<SkillType> requiredSkills, ServiceArea area) {
        List<ServiceWorker> workers = serviceWorkerRepository.findByActive(true);
        return workers.stream()
                .filter(w -> hasRequiredSkill(w, requiredSkills))
                .filter(w -> canServeArea(w, area))
                .collect(Collectors.toList());
    }

    private boolean hasRequiredSkill(ServiceWorker worker, List<SkillType> requiredSkills) {
        if (worker.getSkills() == null || requiredSkills == null) {
            return false;
        }
        return requiredSkills.stream().anyMatch(s -> worker.getSkills().contains(s));
    }

    private boolean canServeArea(ServiceWorker worker, ServiceArea area) {
        if (worker.getServiceAreas() == null) {
            return false;
        }
        return worker.getServiceAreas().contains(area);
    }

    private List<ServiceWorker> filterByAvailableTime(List<ServiceWorker> workers, LocalDateTime serviceTime, Integer durationMinutes) {
        List<ServiceWorker> result = new ArrayList<>();
        DayOfWeek dayOfWeek = serviceTime.getDayOfWeek();
        LocalTime startTime = serviceTime.toLocalTime();
        LocalTime endTime = startTime.plusMinutes(durationMinutes);

        for (ServiceWorker worker : workers) {
            if (isAvailableAtTime(worker, dayOfWeek, startTime, endTime)) {
                result.add(worker);
            }
        }
        return result;
    }

    private boolean isAvailableAtTime(ServiceWorker worker, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        log.info("检查服务人员 {} 在 {} {}~{} 是否可用", worker.getName(), dayOfWeek, startTime, endTime);
        
        if (worker.getAvailableTimes() == null) {
            log.warn("服务人员 {} 的 availableTimes 为 null", worker.getName());
            return false;
        }
        
        log.info("服务人员 {} 的 availableTimes keys: {}", worker.getName(), worker.getAvailableTimes().keySet());
        
        List<TimeSlot> slots = worker.getAvailableTimes().get(dayOfWeek);
        if (slots == null || slots.isEmpty()) {
            log.warn("服务人员 {} 在 {} 没有可用时间段", worker.getName(), dayOfWeek);
            return false;
        }
        
        for (TimeSlot slot : slots) {
            log.info("检查时间段: {}~{} (服务时间: {}~{})", 
                    slot.getStartTime(), slot.getEndTime(), startTime, endTime);
            
            boolean startTimeInSlot = !startTime.isBefore(slot.getStartTime()) && startTime.isBefore(slot.getEndTime());
            log.info("条件: 服务开始时间({}) 在时间段({}~{})内 ? {}", 
                    startTime, slot.getStartTime(), slot.getEndTime(), startTimeInSlot);
            
            if (startTimeInSlot) {
                log.info("服务人员 {} 在 {} 时间段可用", worker.getName(), slot);
                return true;
            }
        }
        log.warn("服务人员 {} 在 {} 没有匹配的时间段", worker.getName(), dayOfWeek);
        return false;
    }

    private List<ServiceWorker> sortCandidates(List<ServiceWorker> workers) {
        return workers.stream()
                .sorted(Comparator.comparing(ServiceWorker::getCurrentTaskCount)
                        .thenComparing(ServiceWorker::getComplaintCount)
                        .thenComparing(ServiceWorker::getRating, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public boolean reDispatchOrder(Order order) {
        log.info("重新派单，订单ID: {}", order.getId());

        Optional<ServiceWorker> currentWorkerOpt = serviceWorkerRepository.findById(order.getServiceWorkerId());
        if (currentWorkerOpt.isPresent()) {
            ServiceWorker currentWorker = currentWorkerOpt.get();
            currentWorker.setCurrentTaskCount(Math.max(0, currentWorker.getCurrentTaskCount() - 1));
            serviceWorkerRepository.save(currentWorker);
        }

        Integer maxAttempts = 3;
        if (order.getDispatchAttempts() != null && order.getDispatchAttempts() >= maxAttempts) {
            log.warn("订单派单尝试次数已达上限，订单ID: {}", order.getId());
            order.setStatus(OrderStatus.CANCELLED);
            order.setRemark("多次派单失败，订单自动取消");
            orderRepository.save(order);
            return false;
        }

        try {
            dispatchOrder(order);
            return true;
        } catch (BusinessException e) {
            log.warn("重新派单失败: {}", e.getMessage());
            return false;
        }
    }
}
