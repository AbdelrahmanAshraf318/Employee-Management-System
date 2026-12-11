package com.example.Employee.Management.System.controller;

import com.example.Employee.Management.System.dtos.*;
import com.example.Employee.Management.System.models.LeaveStatus;
import com.example.Employee.Management.System.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class LeaveController {
    private final LeaveService leave;
    public LeaveController(LeaveService leave) { this.leave = leave; }

    @GetMapping("/me/{companyId}/leave-requests")
    public List<LeaveResponse> mine(@PathVariable UUID companyId) { return leave.mine(companyId); }

    @PostMapping("/me/{companyId}/leave-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveResponse submit(@PathVariable UUID companyId, @Valid @RequestBody LeaveCreateRequest request) { return leave.submit(companyId, request); }

    @GetMapping("/companies/{companyId}/leave-requests")
    public List<LeaveResponse> team(@PathVariable UUID companyId, @RequestParam(required=false) LeaveStatus status) { return leave.team(companyId, status); }

    @PatchMapping("/companies/{companyId}/leave-requests/{requestId}/review")
    public LeaveResponse review(@PathVariable UUID companyId, @PathVariable UUID requestId, @Valid @RequestBody LeaveReviewRequest request) {
        return leave.review(companyId, requestId, request);
    }
}
