package com.housekeeping.repository;

import com.housekeeping.entity.Settlement;
import com.housekeeping.enums.SettlementStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class SettlementRepository {

    private final Map<Long, Settlement> settlements = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Settlement save(Settlement settlement) {
        if (settlement.getId() == null) {
            settlement.setId(idGenerator.getAndIncrement());
        }
        settlements.put(settlement.getId(), settlement);
        return settlement;
    }

    public Optional<Settlement> findById(Long id) {
        return Optional.ofNullable(settlements.get(id));
    }

    public Optional<Settlement> findBySettlementNo(String settlementNo) {
        return settlements.values().stream()
                .filter(s -> settlementNo.equals(s.getSettlementNo()))
                .findFirst();
    }

    public List<Settlement> findAll() {
        return new ArrayList<>(settlements.values());
    }

    public List<Settlement> findByServiceWorkerId(Long serviceWorkerId) {
        return settlements.values().stream()
                .filter(s -> serviceWorkerId.equals(s.getServiceWorkerId()))
                .collect(Collectors.toList());
    }

    public List<Settlement> findByStatus(SettlementStatus status) {
        return settlements.values().stream()
                .filter(s -> status.equals(s.getStatus()))
                .collect(Collectors.toList());
    }

    public void deleteById(Long id) {
        settlements.remove(id);
    }

    public boolean existsById(Long id) {
        return settlements.containsKey(id);
    }
}
