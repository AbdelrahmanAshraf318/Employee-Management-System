package com.example.Employee.Management.System.controller;

import com.example.Employee.Management.System.dtos.CompanyNameRequest;
import com.example.Employee.Management.System.dtos.CompanyResponse;
import com.example.Employee.Management.System.dtos.MembershipResponse;
import com.example.Employee.Management.System.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {
    private final CompanyService companyService;
    public CompanyController(CompanyService companyService) { this.companyService = companyService; }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyResponse create(@Valid @RequestBody CompanyNameRequest request) { return companyService.create(request.company_name()); }

    @GetMapping("/{companyName}/company")
    public UUID getIdByName(@PathVariable String companyName) { return companyService.getCompanyIdByName(companyName); }

    @GetMapping
    public List<CompanyResponse> list() { return companyService.list(); }

    @GetMapping("/workspaces")
    public List<MembershipResponse> workspaces() { return companyService.workspaces(); }

    @GetMapping("/{id}")
    public CompanyResponse get(@PathVariable UUID id) { return companyService.get(id); }

    @PatchMapping("/{id}")
    public CompanyResponse update(@PathVariable UUID id, @Valid @RequestBody CompanyNameRequest request) {
        return companyService.update(id, request.company_name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) { companyService.delete(id); }
}
