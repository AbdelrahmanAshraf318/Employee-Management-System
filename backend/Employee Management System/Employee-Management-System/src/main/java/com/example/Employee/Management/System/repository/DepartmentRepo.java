package com.example.Employee.Management.System.repository;

import com.example.Employee.Management.System.models.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@CrossOrigin("http://localhost:4200")
@Repository
public interface DepartmentRepo extends JpaRepository<Department, UUID>
{
    List<Department> findByCompanyId(UUID id);
    long countByCompanyId(UUID id);
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Department d WHERE d.company.id = :companyId AND LOWER(d.dept_name) = LOWER(:deptName)")
    boolean departmentNameExists(@Param("companyId") UUID companyId, @Param("deptName") String deptName);

    Optional<Department> findByIdAndCompanyId(UUID departmentId, UUID companyId);
    boolean existsByIdAndCompanyId(UUID departmentId, UUID companyId);
    void deleteByIdAndCompanyId(UUID departmentId, UUID companyId);

}
