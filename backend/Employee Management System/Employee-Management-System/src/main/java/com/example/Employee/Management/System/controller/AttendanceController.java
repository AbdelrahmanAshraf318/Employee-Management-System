package com.example.Employee.Management.System.controller;

import com.example.Employee.Management.System.dtos.AttendanceResponse;
import com.example.Employee.Management.System.dtos.ClockOutRequest;
import com.example.Employee.Management.System.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AttendanceController {
    private final AttendanceService attendance;
    public AttendanceController(AttendanceService attendance) { this.attendance=attendance; }

    @PostMapping("/me/{companyId}/attendance/clock-in")
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceResponse clockIn(@PathVariable UUID companyId) { return attendance.clockIn(companyId); }

    @PostMapping("/me/{companyId}/attendance/clock-out")
    public AttendanceResponse clockOut(@PathVariable UUID companyId, @Valid @RequestBody(required=false) ClockOutRequest request) {
        return attendance.clockOut(companyId, request==null?null:request.note());
    }

    @GetMapping("/me/{companyId}/attendance")
    public List<AttendanceResponse> mine(@PathVariable UUID companyId,
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        if(to.isBefore(from)) throw new IllegalArgumentException("Date range is invalid");
        return attendance.mine(companyId,from,to);
    }

    @GetMapping("/companies/{companyId}/attendance")
    public List<AttendanceResponse> company(@PathVariable UUID companyId,
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        if(to.isBefore(from)) throw new IllegalArgumentException("Date range is invalid");
        return attendance.company(companyId,from,to);
    }
}
