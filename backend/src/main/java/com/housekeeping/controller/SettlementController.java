package com.housekeeping.controller;

import com.housekeeping.entity.Settlement;
import com.housekeeping.enums.SettlementStatus;
import com.housekeeping.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllSettlements() {
        List<Settlement> settlements = settlementService.getAllSettlements();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", settlements);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSettlementById(@PathVariable Long id) {
        Settlement settlement = settlementService.getSettlementById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", settlement);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/worker/{workerId}")
    public ResponseEntity<Map<String, Object>> getSettlementsByWorker(@PathVariable Long workerId) {
        List<Settlement> settlements = settlementService.getSettlementsByServiceWorkerId(workerId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", settlements);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getSettlementsByStatus(@PathVariable String status) {
        SettlementStatus settlementStatus = SettlementStatus.valueOf(status.toUpperCase());
        List<Settlement> settlements = settlementService.getSettlementsByStatus(settlementStatus);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", settlements);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/settle")
    public ResponseEntity<Map<String, Object>> settleSettlement(@PathVariable Long id) {
        Settlement settlement = settlementService.settle(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", settlement);
        result.put("message", "结算完成");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/adjust")
    public ResponseEntity<Map<String, Object>> adjustSettlement(
            @PathVariable Long id,
            @RequestParam BigDecimal adjustmentAmount,
            @RequestParam(required = false) String reason) {
        if (reason == null) {
            reason = "系统调整";
        }
        Settlement settlement = settlementService.adjustSettlement(id, adjustmentAmount, reason);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", settlement);
        result.put("message", "结算单已调整");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelSettlement(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        if (reason == null) {
            reason = "用户取消";
        }
        Settlement settlement = settlementService.cancelSettlement(id, reason);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", settlement);
        result.put("message", "结算单已取消");
        return ResponseEntity.ok(result);
    }
}
