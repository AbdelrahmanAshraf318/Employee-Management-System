import { Component, OnInit } from '@angular/core';
import { EmployeeService, Company, Department, Employee, EmployeeCreate, Workspace, LeaveRequest, Attendance, AuditEvent } from '../../services/employee/employee.service';
import { AuthService } from '../../services/auth/auth.service';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-employee-component',
  templateUrl: './employee-component.component.html',
  styleUrls: ['./employee-component.component.css']
})
export class EmployeeComponentComponent implements OnInit {
  companies: Company[] = [];
  departments: Department[] = [];
  employees: Employee[] = [];
  selectedCompanyId = '';
  activeTab: 'employees' | 'departments' | 'leave' | 'attendance' | 'audit' = 'employees';
  workspaces: Workspace[] = [];
  leaveRequests: LeaveRequest[] = [];
  attendance: Attendance[] = [];
  auditEvents: AuditEvent[] = [];
  leaveDraft = { leaveType: 'Annual leave', startDate: '', endDate: '', reason: '' };
  query = '';
  statusFilter = 'All status';
  newCompanyName = '';
  newDepartmentName = '';
  editingEmployee: Employee | null = null;
  showEmployeeForm = false;
  employeeCreate: EmployeeCreate = this.emptyEmployeeDraft();
  editingCompany = false;
  companyDraft = '';
  employeeDraft: Partial<Employee> = {};
  loading = true;
  saving = false;
  error = '';
  notice = '';

  constructor(private data: EmployeeService, public auth: AuthService, private router: Router) {}

  ngOnInit(): void {
    forkJoin({ companies: this.data.getCompanies(), workspaces: this.data.getWorkspaces() }).subscribe({
      next: result => {
        this.workspaces = result.workspaces || [];
        this.companies = result.companies || [];
        this.selectedCompanyId = this.companies[0]?.id || '';
        if (this.workspaces.find(workspace => workspace.companyId === this.selectedCompanyId)?.role === 'EMPLOYEE') this.activeTab = 'leave';
        this.loading = false;
        if (this.selectedCompanyId) this.loadCompanyData();
      },
      error: () => { this.loading = false; this.error = 'Could not load companies. Check that the API is running and you are signed in.'; }
    });
  }

  get selectedCompany(): Company | undefined { return this.companies.find(company => company.id === this.selectedCompanyId); }
  get selectedWorkspace(): Workspace | undefined { return this.workspaces.find(workspace => workspace.companyId === this.selectedCompanyId); }
  get canManage(): boolean { return ['OWNER', 'HR_ADMIN', 'MANAGER', 'PAYROLL'].includes(this.selectedWorkspace?.role || ''); }
  get canReview(): boolean { return ['OWNER', 'HR_ADMIN', 'MANAGER'].includes(this.selectedWorkspace?.role || ''); }
  get canEditPeople(): boolean { return ['OWNER', 'HR_ADMIN', 'MANAGER'].includes(this.selectedWorkspace?.role || ''); }
  get canAudit(): boolean { return ['OWNER', 'HR_ADMIN'].includes(this.selectedWorkspace?.role || ''); }
  get activeCount(): number { return this.employees.filter(employee => employee.status === 'Hired' || !employee.status).length; }

  get filteredEmployees(): Employee[] {
    const q = this.query.trim().toLowerCase();
    return this.employees.filter(employee => {
      const matchesQuery = !q || [employee.name, employee.email, employee.designation, employee.department?.dept_name]
        .some(value => (value || '').toLowerCase().includes(q));
      return matchesQuery && (this.statusFilter === 'All status' || employee.status === this.statusFilter);
    });
  }

  loadCompanyData(): void {
    if (!this.selectedCompanyId) return;
    this.error = '';
    const companyId = this.selectedCompanyId;
    this.data.myLeave(companyId).subscribe({ next: value => this.leaveRequests = value || [], error: () => this.leaveRequests = [] });
    if (this.canManage) {
      this.data.getDepartments(companyId).subscribe({ next: value => this.departments = value || [], error: () => this.error = 'Departments could not be loaded.' });
      this.data.getEmployees(companyId).subscribe({ next: value => this.employees = value || [], error: () => { this.employees = []; this.error = 'People directory is unavailable for your workspace role.'; } });
      if (this.canReview) {
        this.data.teamLeave(companyId).subscribe({ next: value => this.leaveRequests = value || [], error: () => undefined });
        this.data.teamAttendance(companyId).subscribe({ next: value => this.attendance = value || [], error: () => this.attendance = [] });
      } else this.data.myAttendance(companyId).subscribe({ next: value => this.attendance = value || [], error: () => this.attendance = [] });
    } else {
      this.departments = []; this.employees = [];
      this.data.myAttendance(companyId).subscribe({ next: value => this.attendance = value || [], error: () => this.attendance = [] });
    }
    if (this.canAudit) this.data.getAudit(companyId).subscribe({ next: value => this.auditEvents = value || [], error: () => this.auditEvents = [] });
  }

  selectCompany(id: string): void { this.selectedCompanyId = id; this.employees = []; this.departments = []; this.loadCompanyData(); }

  submitLeave(): void {
    if (!this.selectedCompanyId || !this.leaveDraft.startDate || !this.leaveDraft.endDate || !this.leaveDraft.reason.trim()) return;
    this.saving = true;
    this.data.submitLeave(this.selectedCompanyId, this.leaveDraft).subscribe({
      next: request => { this.leaveRequests = [request, ...this.leaveRequests]; this.leaveDraft = { leaveType: 'Annual leave', startDate: '', endDate: '', reason: '' }; this.notice = 'Leave request submitted.'; this.saving = false; },
      error: err => { this.error = err.error?.message || 'Could not submit leave request.'; this.saving = false; }
    });
  }
  reviewLeave(request: LeaveRequest, status: 'APPROVED' | 'REJECTED'): void {
    this.data.reviewLeave(this.selectedCompanyId, request.id, status, '').subscribe({ next: updated => { this.leaveRequests = this.leaveRequests.map(item => item.id === updated.id ? updated : item); this.notice = `Leave request ${status.toLowerCase()}.`; }, error: err => this.error = err.error?.message || 'Could not review this request.' });
  }
  clock(action: 'in' | 'out'): void {
    const call = action === 'in' ? this.data.clockIn(this.selectedCompanyId) : this.data.clockOut(this.selectedCompanyId);
    call.subscribe({ next: record => { this.attendance = [record, ...this.attendance.filter(item => item.id !== record.id)]; this.notice = action === 'in' ? 'Clocked in.' : 'Clocked out.'; }, error: err => this.error = err.error?.message || 'Could not update attendance.' });
  }
  exportPeople(): void {
    const rows = [['Name', 'Email', 'Username', 'Job title', 'Department', 'Status', 'Hire date', 'Phone', 'Address'], ...this.filteredEmployees.map(person => [person.name, person.email, person.username, person.designation, person.department?.dept_name, person.status, person.hiredOn, person.phoneNumber, person.address])];
    this.downloadCsv(rows, 'people-directory.csv');
  }
  exportAttendance(): void {
    const rows = [['Employee', 'Work date', 'Clock in', 'Clock out', 'Minutes worked', 'Note'], ...this.attendance.map(record => [record.employeeName, record.workDate, record.clockIn, record.clockOut || '', record.minutesWorked, record.employeeNote || ''])];
    this.downloadCsv(rows, 'attendance.csv');
  }
  private downloadCsv(rows: unknown[][], filename: string): void {
    const csv = rows.map(row => row.map(value => {
      let text = String(value ?? '');
      if (/^[=+@\-]/.test(text)) text = `'${text}`;
      return `"${text.replace(/"/g, '""')}"`;
    }).join(',')).join('\r\n');
    const url = URL.createObjectURL(new Blob([`\uFEFF${csv}`], { type: 'text/csv;charset=utf-8' }));
    const link = document.createElement('a'); link.href = url; link.download = filename; link.click(); URL.revokeObjectURL(url);
  }

  private emptyEmployeeDraft(): EmployeeCreate {
    return { name: '', email: '', username: '', password: '', designation: '', hiredOn: new Date().toISOString().slice(0, 10), address: '', phoneNumber: '', departmentId: '', workingHours: 40, hourlyRate: 0, status: 'Hired' };
  }

  addEmployee(): void {
    if (!this.selectedCompanyId || !this.employeeCreate.departmentId || this.saving) return;
    this.saving = true;
    this.data.createEmployee(this.selectedCompanyId, { ...this.employeeCreate, phoneNumber: this.employeeCreate.phoneNumber || undefined }).subscribe({
      next: employee => { this.employees = [...this.employees, employee]; this.showEmployeeForm = false; this.employeeCreate = this.emptyEmployeeDraft(); this.notice = 'Employee account and profile created.'; this.saving = false; },
      error: err => { this.error = err.error?.message || 'Could not create employee. Check that username and email are unique.'; this.saving = false; }
    });
  }

  renameDepartment(department: Department): void {
    const name = window.prompt('Department name', department.dept_name)?.trim();
    if (!name || name === department.dept_name) return;
    this.data.updateDepartment(this.selectedCompanyId, department.id, name).subscribe({
      next: updated => { this.departments = this.departments.map(item => item.id === updated.id ? updated : item); this.notice = 'Department renamed.'; },
      error: err => this.error = err.error?.message || 'Could not rename department.'
    });
  }

  openCompanyEditor(): void { this.companyDraft = this.selectedCompany?.company_name || ''; this.editingCompany = true; }
  renameCompany(): void {
    if (!this.companyDraft.trim()) return;
    this.data.updateCompany(this.selectedCompanyId, this.companyDraft.trim()).subscribe({
      next: company => { this.companies = this.companies.map(item => item.id === company.id ? company : item); this.editingCompany = false; this.notice = 'Company name updated.'; },
      error: err => this.error = err.error?.message || 'Could not update company.'
    });
  }
  removeCompany(): void {
    if (!this.selectedCompany || !window.confirm(`Delete ${this.selectedCompany.company_name}? This also removes its empty departments.`)) return;
    this.data.deleteCompany(this.selectedCompanyId).subscribe({
      next: () => { this.companies = this.companies.filter(item => item.id !== this.selectedCompanyId); this.selectedCompanyId = this.companies[0]?.id || ''; this.employees = []; this.departments = []; if (this.selectedCompanyId) this.loadCompanyData(); this.notice = 'Company deleted.'; },
      error: err => this.error = err.error?.message || 'Remove employees before deleting this company.'
    });
  }

  addCompany(): void {
    const name = this.newCompanyName.trim();
    if (!name || this.saving) return;
    this.saving = true;
    this.data.createCompany(name).subscribe({
      next: company => { this.companies = [...this.companies, company]; this.workspaces = [...this.workspaces, { companyId: company.id, companyName: company.company_name, role: this.auth.getRole() === 'ADMIN' ? 'OWNER' : 'HR_ADMIN' }]; this.newCompanyName = ''; this.selectCompany(company.id); this.notice = `${company.company_name} is ready.`; this.saving = false; },
      error: () => { this.error = 'Could not create company. The name may already be in use.'; this.saving = false; }
    });
  }

  addDepartment(): void {
    const name = this.newDepartmentName.trim();
    if (!name || !this.selectedCompanyId || this.saving) return;
    this.saving = true;
    this.data.createDepartment(this.selectedCompanyId, name).subscribe({
      next: department => { this.departments = [...this.departments, department]; this.newDepartmentName = ''; this.notice = 'Department added.'; this.saving = false; },
      error: () => { this.error = 'Could not add department. Check the name and try again.'; this.saving = false; }
    });
  }

  removeDepartment(department: Department): void {
    if (!this.selectedCompanyId || !window.confirm(`Delete ${department.dept_name}?`)) return;
    this.data.deleteDepartment(this.selectedCompanyId, department.id).subscribe({
      next: () => { this.departments = this.departments.filter(item => item.id !== department.id); this.notice = 'Department deleted.'; },
      error: () => this.error = 'Could not delete department. Departments containing employees may not be removable.'
    });
  }

  editEmployee(employee: Employee): void {
    this.editingEmployee = employee;
    this.employeeDraft = { address: employee.address || '', phoneNumber: employee.phoneNumber || '', email: employee.email || '' };
  }

  saveEmployee(): void {
    if (!this.editingEmployee || !this.selectedCompanyId || this.saving) return;
    this.saving = true;
    const updates = { ...this.employeeDraft };
    if (!updates.phoneNumber) delete updates.phoneNumber;
    this.data.updateEmployee(this.selectedCompanyId, this.editingEmployee.id, updates).subscribe({
      next: updated => { this.employees = this.employees.map(employee => employee.id === updated.id ? { ...employee, ...updated } : employee); this.editingEmployee = null; this.notice = 'Employee details updated.'; this.saving = false; },
      error: () => { this.error = 'Could not update employee details. Verify the phone number uses 11 digits.'; this.saving = false; }
    });
  }

  removeEmployee(employee: Employee): void {
    if (!this.selectedCompanyId || !window.confirm(`Remove ${employee.name} from the employee directory?`)) return;
    this.data.deleteEmployee(this.selectedCompanyId, employee.id).subscribe({
      next: () => { this.employees = this.employees.filter(item => item.id !== employee.id); this.notice = 'Employee removed.'; },
      error: () => this.error = 'Could not remove employee.'
    });
  }

  logout(): void { this.auth.logout(); this.router.navigate(['/login']); }
  clearMessages(): void { this.error = ''; this.notice = ''; }
  initials(name?: string): string { return (name || '?').split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase(); }
}
