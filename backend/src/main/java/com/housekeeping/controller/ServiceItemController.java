package com.housekeeping.controller;

import com.housekeeping.entity.ServiceItem;
import com.housekeeping.repository.ServiceItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-items")
@RequiredArgsConstructor
public class ServiceItemController {

    private final ServiceItemRepository serviceItemRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllServiceItems() {
        List<ServiceItem> items = serviceItemRepository.findByEnabled(true);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", items);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllServiceItemsAdmin() {
        List<ServiceItem> items = serviceItemRepository.findAll();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", items);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getServiceItemById(@PathVariable Long id) {
        return serviceItemRepository.findById(id)
                .map(item -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("data", item);
                    return ResponseEntity.ok(result);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createServiceItem(@RequestBody ServiceItem serviceItem) {
        serviceItem.setId(null);
        if (serviceItem.getEnabled() == null) {
            serviceItem.setEnabled(true);
        }
        ServiceItem saved = serviceItemRepository.save(serviceItem);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", saved);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateServiceItem(@PathVariable Long id, @RequestBody ServiceItem serviceItem) {
        return serviceItemRepository.findById(id)
                .map(existing -> {
                    serviceItem.setId(id);
                    ServiceItem saved = serviceItemRepository.save(serviceItem);
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("data", saved);
                    return ResponseEntity.ok(result);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteServiceItem(@PathVariable Long id) {
        if (serviceItemRepository.existsById(id)) {
            serviceItemRepository.deleteById(id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }
}
