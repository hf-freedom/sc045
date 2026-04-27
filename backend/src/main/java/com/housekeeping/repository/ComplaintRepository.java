package com.housekeeping.repository;

import com.housekeeping.entity.Complaint;
import com.housekeeping.enums.ComplaintStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ComplaintRepository {

    private final Map<Long, Complaint> complaints = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Complaint save(Complaint complaint) {
        if (complaint.getId() == null) {
            complaint.setId(idGenerator.getAndIncrement());
        }
        complaints.put(complaint.getId(), complaint);
        return complaint;
    }

    public Optional<Complaint> findById(Long id) {
        return Optional.ofNullable(complaints.get(id));
    }

    public List<Complaint> findAll() {
        return new ArrayList<>(complaints.values());
    }

    public List<Complaint> findByOrderId(Long orderId) {
        return complaints.values().stream()
                .filter(c -> orderId.equals(c.getOrderId()))
                .collect(Collectors.toList());
    }

    public List<Complaint> findByServiceWorkerId(Long serviceWorkerId) {
        return complaints.values().stream()
                .filter(c -> serviceWorkerId.equals(c.getServiceWorkerId()))
                .collect(Collectors.toList());
    }

    public List<Complaint> findByStatus(ComplaintStatus status) {
        return complaints.values().stream()
                .filter(c -> status.equals(c.getStatus()))
                .collect(Collectors.toList());
    }

    public void deleteById(Long id) {
        complaints.remove(id);
    }

    public boolean existsById(Long id) {
        return complaints.containsKey(id);
    }
}
