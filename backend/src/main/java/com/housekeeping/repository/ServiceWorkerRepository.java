package com.housekeeping.repository;

import com.housekeeping.entity.ServiceWorker;
import com.housekeeping.enums.ServiceArea;
import com.housekeeping.enums.SkillType;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ServiceWorkerRepository {

    private final Map<Long, ServiceWorker> serviceWorkers = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public ServiceWorker save(ServiceWorker worker) {
        if (worker.getId() == null) {
            worker.setId(idGenerator.getAndIncrement());
        }
        serviceWorkers.put(worker.getId(), worker);
        return worker;
    }

    public Optional<ServiceWorker> findById(Long id) {
        return Optional.ofNullable(serviceWorkers.get(id));
    }

    public List<ServiceWorker> findAll() {
        return new ArrayList<>(serviceWorkers.values());
    }

    public List<ServiceWorker> findByActive(Boolean active) {
        List<ServiceWorker> result = new ArrayList<>();
        for (ServiceWorker worker : serviceWorkers.values()) {
            if (active.equals(worker.getActive())) {
                result.add(worker);
            }
        }
        return result;
    }

    public List<ServiceWorker> findBySkillAndArea(SkillType skill, ServiceArea area) {
        List<ServiceWorker> result = new ArrayList<>();
        for (ServiceWorker worker : serviceWorkers.values()) {
            if (Boolean.TRUE.equals(worker.getActive()) 
                && worker.getSkills() != null 
                && worker.getSkills().contains(skill)
                && worker.getServiceAreas() != null
                && worker.getServiceAreas().contains(area)) {
                result.add(worker);
            }
        }
        return result;
    }

    public List<ServiceWorker> findBySkillsAndAreas(List<SkillType> skills, List<ServiceArea> areas) {
        List<ServiceWorker> result = new ArrayList<>();
        for (ServiceWorker worker : serviceWorkers.values()) {
            if (Boolean.TRUE.equals(worker.getActive())
                && worker.getSkills() != null
                && worker.getSkills().stream().anyMatch(skills::contains)
                && worker.getServiceAreas() != null
                && worker.getServiceAreas().stream().anyMatch(areas::contains)) {
                result.add(worker);
            }
        }
        return result;
    }

    public void deleteById(Long id) {
        serviceWorkers.remove(id);
    }

    public boolean existsById(Long id) {
        return serviceWorkers.containsKey(id);
    }
}
