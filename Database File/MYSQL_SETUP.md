# MySQL setup

The Spring Boot backend now uses MySQL. Defaults in `application.properties` match the local development database used here:

- URL: `jdbc:mysql://localhost:3306/employee_management_system`
- Username: `root`
- Password: `root`

Override these with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables when needed. Set `JWT_SECRET` to a private secret of at least 64 bytes outside local development.

Run `mysql_demo_seed.sql` to create the database and insert the example company, memberships, accounts, departments, and employees. Then start the backend; Hibernate creates/updates the leave, attendance, and audit tables as well as adding any newer columns. The seed is repeatable for its demo records.

Demo logins use `admin` or `manager`, with password `password`. These are local demo credentials; replace them before deployment. New employee accounts should be created from the management workspace so the account, company, and department are linked together.

Employee salary and days-employed values are calculated by the application when an employee is saved. Company and department employee counts are recalculated by the management services.

## Workspace features

- Each signed-in user sees only companies where they have an active membership. Workspace roles are `OWNER`, `HR_ADMIN`, `MANAGER`, `PAYROLL`, `RECRUITER`, and `EMPLOYEE`.
- Owners and HR admins manage company settings and can read the workspace audit log. Managers handle people, departments, attendance reporting, and leave approvals. Employees can submit their own leave requests and clock in/out.
- Employee offboarding deactivates access and keeps the employee record for history. Archiving a company deactivates its workspace and memberships.
- Leave requests reject invalid ranges and overlapping pending/approved requests; managers cannot approve their own request. Attendance prevents duplicate clock-ins for an employee on the same date.

This is a local product foundation. Payment processing, payroll-provider integrations, SSO, MFA, email delivery, and production document storage still need their provider credentials and deployment configuration before they can be enabled.
