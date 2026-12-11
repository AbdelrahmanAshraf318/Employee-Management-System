package com.example.Employee.Management.System.models;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="ATTENDANCE_RECORD", uniqueConstraints=@UniqueConstraint(name="uk_attendance_employee_date", columnNames={"employee_id","work_date"}),
       indexes=@Index(name="idx_attendance_company_date", columnList="company_id,work_date"))
public class AttendanceRecord {
    @Id @GeneratedValue(strategy=GenerationType.UUID) @Column(name="attendance_id", columnDefinition="BINARY(16)") private UUID id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="company_id", nullable=false) private Company company;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="employee_id", nullable=false) private Employee employee;
    @Column(name="work_date", nullable=false) private LocalDate workDate;
    @Column(name="clock_in", nullable=false) private LocalDateTime clockIn;
    @Column(name="clock_out") private LocalDateTime clockOut;
    @Column(name="employee_note", length=500) private String employeeNote;
    protected AttendanceRecord() { }
    public AttendanceRecord(Company company, Employee employee, LocalDate workDate, LocalDateTime clockIn) { this.company=company; this.employee=employee; this.workDate=workDate; this.clockIn=clockIn; }
    public UUID getId(){return id;} public Company getCompany(){return company;} public Employee getEmployee(){return employee;}
    public LocalDate getWorkDate(){return workDate;} public LocalDateTime getClockIn(){return clockIn;} public LocalDateTime getClockOut(){return clockOut;}
    public String getEmployeeNote(){return employeeNote;}
    public void clockOut(LocalDateTime time, String note){this.clockOut=time;this.employeeNote=note;}
}
