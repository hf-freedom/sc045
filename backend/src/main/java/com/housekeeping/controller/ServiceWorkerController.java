package com.housekeeping.controller;

import com.housekeeping.entity.ServiceWorker;
import com.housekeeping.repository.ServiceWorkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-workers")
@RequiredArgsConstructor
public class ServiceWorkerController {

    private final ServiceWorkerRepository serviceWorkerRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllServiceWorkers() {
        List<ServiceWorker> workers = serviceWorkerRepository.findByActive(true);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", workers);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllServiceWorkersAdmin() {
        List<ServiceWorker> workers = serviceWorkerRepository.findAll();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", workers);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getServiceWorkerById(@PathVariable Long id) {
        return serviceWorkerRepository.findById(id)
                .map(worker -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("data", worker);
                    return ResponseEntity.ok(result);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createServiceWorker(@RequestBody ServiceWorker serviceWorker) {
        serviceWorker.setId(null);
        if (serviceWorker.getActive() == null) {
            serviceWorker.setActive(true);
        }
        if (serviceWorker.getRating() == null) {
            serviceWorker.setRating(new java.math.BigDecimal("4.5"));
        }
        if (serviceWorker.getTotalOrders() == null) {
            serviceWorker.setTotalOrders(0);
        }
        if (serviceWorker.getComplaintCount() == null) {
            serviceWorker.setComplaintCount(0);
        }
        if (serviceWorker.getCurrentTaskCount() == null) {
            serviceWorker.setCurrentTaskCount(0);
        }
        ServiceWorker saved = serviceWorkerRepository.save(serviceWorker);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", saved);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateServiceWorker(@PathVariable Long id, @RequestBody ServiceWorker serviceWorker) {
        return serviceWorkerRepository.findById(id)
                .map(existing -> {
                    serviceWorker.setId(id);
                    ServiceWorker saved = serviceWorkerRepository.save(serviceWorker);
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("data", saved);
                    return ResponseEntity.ok(result);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteServiceWorker(@PathVariable Long id) {
        if (serviceWorkerRepository.existsById(id)) {
            serviceWorkerRepository.deleteById(id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }
}
