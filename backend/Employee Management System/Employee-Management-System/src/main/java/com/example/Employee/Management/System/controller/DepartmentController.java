package com.example.Employee.Management.System.controller;

import com.example.Employee.Management.System.dtos.DepartmentResponse;
import com.example.Employee.Management.System.dtos.DepartmentUpdateRequest;
import com.example.Employee.Management.System.service.DepartmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService departmentService;
    public DepartmentController(DepartmentService departmentService) { this.departmentService = departmentService; }

    @GetMapping("/{companyId}")
    public List<DepartmentResponse> list(@PathVariable UUID companyId) { return departmentService.list(companyId); }

    @PostMapping("/company/{companyId}")
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@PathVariable UUID companyId, @Valid @RequestBody DepartmentUpdateRequest request) {
        return departmentService.create(companyId, request.dept_name());
    }

    @PutMapping("/{companyId}/{departmentId}")
    public DepartmentResponse update(@PathVariable UUID companyId, @PathVariable UUID departmentId,
                                     @Valid @RequestBody DepartmentUpdateRequest request) {
        return departmentService.update(companyId, departmentId, request.dept_name());
    }

    @DeleteMapping("/{companyId}/{departmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID companyId, @PathVariable UUID departmentId) {
        departmentService.delete(companyId, departmentId);
    }
}
