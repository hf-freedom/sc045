package com.housekeeping.repository;

import com.housekeeping.entity.ServiceItem;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ServiceItemRepository {

    private final Map<Long, ServiceItem> serviceItems = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public ServiceItem save(ServiceItem serviceItem) {
        if (serviceItem.getId() == null) {
            serviceItem.setId(idGenerator.getAndIncrement());
        }
        serviceItems.put(serviceItem.getId(), serviceItem);
        return serviceItem;
    }

    public Optional<ServiceItem> findById(Long id) {
        return Optional.ofNullable(serviceItems.get(id));
    }

    public List<ServiceItem> findAll() {
        return new ArrayList<>(serviceItems.values());
    }

    public List<ServiceItem> findByEnabled(Boolean enabled) {
        List<ServiceItem> result = new ArrayList<>();
        for (ServiceItem item : serviceItems.values()) {
            if (enabled.equals(item.getEnabled())) {
                result.add(item);
            }
        }
        return result;
    }

    public void deleteById(Long id) {
        serviceItems.remove(id);
    }

    public boolean existsById(Long id) {
        return serviceItems.containsKey(id);
    }
}
