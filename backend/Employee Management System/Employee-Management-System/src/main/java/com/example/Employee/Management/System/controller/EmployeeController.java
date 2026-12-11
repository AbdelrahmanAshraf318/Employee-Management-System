package com.example.Employee.Management.System.controller;

import com.example.Employee.Management.System.dtos.*;
import com.example.Employee.Management.System.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/employee")
public class EmployeeController {
    private final EmployeeService employeeService;
    public EmployeeController(EmployeeService employeeService) { this.employeeService = employeeService; }

    @PostMapping("/{companyId}/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@PathVariable UUID companyId, @Valid @RequestBody EmployeeCreateRequest request) {
        return employeeService.create(companyId, request);
    }

    @GetMapping("/{companyId}/employees")
    public List<EmployeeResponse> list(@PathVariable UUID companyId) { return employeeService.list(companyId); }

    @GetMapping("/{companyId}/employees/{employeeId}")
    public EmployeeResponse get(@PathVariable UUID companyId, @PathVariable UUID employeeId) { return employeeService.get(companyId, employeeId); }

    @PatchMapping("/{companyId}/employees/{employeeId}")
    public EmployeeResponse update(@PathVariable UUID companyId, @PathVariable UUID employeeId,
                                   @Valid @RequestBody EmployeeUpdateRequest request) {
        return employeeService.update(companyId, employeeId, request);
    }

    @DeleteMapping("/{companyId}/employees/{employeeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID companyId, @PathVariable UUID employeeId) { employeeService.delete(companyId, employeeId); }
}
