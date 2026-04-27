package com.housekeeping.controller;

import com.housekeeping.dto.ComplaintHandleRequest;
import com.housekeeping.dto.ComplaintRequest;
import com.housekeeping.entity.Complaint;
import com.housekeeping.enums.ComplaintStatus;
import com.housekeeping.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createComplaint(@Valid @RequestBody ComplaintRequest request) {
        Complaint complaint = complaintService.createComplaint(request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaint);
        result.put("message", "投诉提交成功");
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllComplaints() {
        List<Complaint> complaints = complaintService.getAllComplaints();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaints);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getComplaintById(@PathVariable Long id) {
        Complaint complaint = complaintService.getComplaintById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaint);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getComplaintsByStatus(@PathVariable String status) {
        ComplaintStatus complaintStatus = ComplaintStatus.valueOf(status.toUpperCase());
        List<Complaint> complaints = complaintService.getComplaintsByStatus(complaintStatus);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaints);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Map<String, Object>> getComplaintsByOrder(@PathVariable Long orderId) {
        List<Complaint> complaints = complaintService.getComplaintsByOrderId(orderId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaints);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/worker/{workerId}")
    public ResponseEntity<Map<String, Object>> getComplaintsByWorker(@PathVariable Long workerId) {
        List<Complaint> complaints = complaintService.getComplaintsByServiceWorkerId(workerId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaints);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/handle")
    public ResponseEntity<Map<String, Object>> handleComplaint(@PathVariable Long id, @Valid @RequestBody ComplaintHandleRequest request) {
        Complaint complaint = complaintService.handleComplaint(id, request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaint);
        result.put("message", "投诉处理完成");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectComplaint(@PathVariable Long id, @RequestParam(required = false) String reason) {
        if (reason == null) {
            reason = "投诉不成立";
        }
        Complaint complaint = complaintService.rejectComplaint(id, reason);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", complaint);
        result.put("message", "投诉已驳回");
        return ResponseEntity.ok(result);
    }
}
