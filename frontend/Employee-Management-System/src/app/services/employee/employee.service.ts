import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface Workspace { companyId: string; companyName: string; role: 'OWNER' | 'HR_ADMIN' | 'MANAGER' | 'PAYROLL' | 'RECRUITER' | 'EMPLOYEE'; }
export interface LeaveRequest { id: string; employeeId: string; employeeName: string; leaveType: string; startDate: string; endDate: string; days: number; reason: string; status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED'; submittedAt: string; reviewedBy?: string; reviewNote?: string; }
export interface Attendance { id: string; employeeId: string; employeeName: string; workDate: string; clockIn: string; clockOut?: string; minutesWorked: number; employeeNote?: string; }
export interface AuditEvent { id: string; actor: string; action: string; entityType: string; summary: string; occurredAt: string; }

export interface Company {
  id: string;
  company_name: string;
  numberOfDepartments: number;
  numberOfEmployees: number;
}

export interface Department {
  id: string;
  dept_name: string;
  numberOfEmployees: number;
  company?: Company;
}

export interface Employee {
  id: string;
  name: string;
  email: string;
  username: string;
  designation: string;
  hiredOn: string;
  address: string;
  phoneNumber: string;
  status: string;
  department: Department;
}

export interface EmployeeCreate {
  name: string; email: string; username: string; password: string; designation: string;
  hiredOn: string; address: string; phoneNumber?: string; departmentId: string;
  workingHours: number; hourlyRate: number; status: string;
}

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private readonly api = 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  getCompanies(): Observable<Company[]> {
    return this.http.get<Company[]>(`${this.api}/api/companies`);
  }

  getWorkspaces(): Observable<Workspace[]> { return this.http.get<Workspace[]>(`${this.api}/api/companies/workspaces`); }
  myLeave(companyId: string): Observable<LeaveRequest[]> { return this.http.get<LeaveRequest[]>(`${this.api}/api/me/${companyId}/leave-requests`); }
  teamLeave(companyId: string): Observable<LeaveRequest[]> { return this.http.get<LeaveRequest[]>(`${this.api}/api/companies/${companyId}/leave-requests`); }
  submitLeave(companyId: string, request: { leaveType: string; startDate: string; endDate: string; reason: string }): Observable<LeaveRequest> { return this.http.post<LeaveRequest>(`${this.api}/api/me/${companyId}/leave-requests`, request); }
  reviewLeave(companyId: string, id: string, status: 'APPROVED' | 'REJECTED', reviewNote: string): Observable<LeaveRequest> { return this.http.patch<LeaveRequest>(`${this.api}/api/companies/${companyId}/leave-requests/${id}/review`, { status, reviewNote }); }
  myAttendance(companyId: string): Observable<Attendance[]> { const { from, to } = this.lastThirtyDays(); return this.http.get<Attendance[]>(`${this.api}/api/me/${companyId}/attendance?from=${from}&to=${to}`); }
  teamAttendance(companyId: string): Observable<Attendance[]> { const { from, to } = this.lastThirtyDays(); return this.http.get<Attendance[]>(`${this.api}/api/companies/${companyId}/attendance?from=${from}&to=${to}`); }
  clockIn(companyId: string): Observable<Attendance> { return this.http.post<Attendance>(`${this.api}/api/me/${companyId}/attendance/clock-in`, {}); }
  clockOut(companyId: string): Observable<Attendance> { return this.http.post<Attendance>(`${this.api}/api/me/${companyId}/attendance/clock-out`, {}); }
  getAudit(companyId: string): Observable<AuditEvent[]> { return this.http.get<AuditEvent[]>(`${this.api}/api/companies/${companyId}/audit`); }

  private lastThirtyDays(): { from: string; to: string } {
    const to = new Date(); const from = new Date(); from.setDate(from.getDate() - 30);
    const iso = (date: Date) => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    return { from: iso(from), to: iso(to) };
  }

  createCompany(company_name: string): Observable<Company> {
    return this.http.post<Company>(`${this.api}/api/companies`, { company_name });
  }

  updateCompany(companyId: string, company_name: string): Observable<Company> {
    return this.http.patch<Company>(`${this.api}/api/companies/${companyId}`, { company_name });
  }

  deleteCompany(companyId: string): Observable<void> {
    return this.http.delete<void>(`${this.api}/api/companies/${companyId}`);
  }

  getDepartments(companyId: string): Observable<Department[]> {
    return this.http.get<Department[]>(`${this.api}/api/departments/${companyId}`);
  }

  createDepartment(companyId: string, dept_name: string): Observable<Department> {
    return this.http.post<Department>(`${this.api}/api/departments/company/${companyId}`, { dept_name, numberOfEmployees: 0 });
  }

  updateDepartment(companyId: string, departmentId: string, dept_name: string): Observable<Department> {
    return this.http.put<Department>(`${this.api}/api/departments/${companyId}/${departmentId}`, { dept_name });
  }

  deleteDepartment(companyId: string, departmentId: string): Observable<void> {
    return this.http.delete<void>(`${this.api}/api/departments/${companyId}/${departmentId}`);
  }

  getEmployees(companyId: string): Observable<Employee[]> {
    return this.http.get<Employee[]>(`${this.api}/employee/${companyId}/employees`);
  }

  createEmployee(companyId: string, employee: EmployeeCreate): Observable<Employee> {
    return this.http.post<Employee>(`${this.api}/employee/${companyId}/employees`, employee);
  }

  updateEmployee(companyId: string, employeeId: string, updates: Partial<Employee>): Observable<Employee> {
    return this.http.patch<Employee>(`${this.api}/employee/${companyId}/employees/${employeeId}`, updates);
  }

  deleteEmployee(companyId: string, employeeId: string): Observable<void> {
    return this.http.delete<void>(`${this.api}/employee/${companyId}/employees/${employeeId}`);
  }
}
