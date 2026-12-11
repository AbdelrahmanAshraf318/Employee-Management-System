package com.example.Employee.Management.System.repository;

import com.example.Employee.Management.System.models.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.Optional;
import java.util.UUID;

@CrossOrigin("http://localhost:4200")
@Repository
public interface CompanyRepo extends JpaRepository<Company, UUID>
{
    @Query("SELECT c FROM COMPANY c WHERE LOWER(c.company_name) = LOWER(:companyName)")
    Optional<Company> findByCompanyName(@Param("companyName") String companyName);
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM COMPANY c WHERE LOWER(c.company_name) = LOWER(:companyName)")
    boolean companyNameExists(@Param("companyName") String companyName);


}
