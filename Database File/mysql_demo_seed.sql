-- Local demo schema and repeatable sample data for MySQL 8.
-- Demo accounts all use password: password. Change these credentials before deployment.

CREATE DATABASE IF NOT EXISTS employee_management_system
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE employee_management_system;

CREATE TABLE IF NOT EXISTS COMPANY (
  company_id BINARY(16) NOT NULL,
  company_name VARCHAR(255) NOT NULL,
  number_of_departments INT NOT NULL DEFAULT 0,
  number_of_employees INT NOT NULL DEFAULT 0,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (company_id),
  UNIQUE KEY uk_company_name (company_name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS USER_TABLE (
  user_id BINARY(16) NOT NULL,
  email VARCHAR(255) NOT NULL,
  name VARCHAR(255) NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(32) NOT NULL,
  username VARCHAR(255) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_user_email (email),
  UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS COMPANY_MEMBERSHIP (
  membership_id BINARY(16) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  membership_role VARCHAR(24) NOT NULL,
  company_id BINARY(16) NOT NULL,
  user_id BINARY(16) NOT NULL,
  PRIMARY KEY (membership_id),
  UNIQUE KEY uk_membership_company_user (company_id, user_id),
  CONSTRAINT fk_membership_company FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE,
  CONSTRAINT fk_membership_user FOREIGN KEY (user_id) REFERENCES USER_TABLE(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS DEPARTMENT (
  department_id BINARY(16) NOT NULL,
  dept_name VARCHAR(255) NOT NULL,
  number_of_employees INT NOT NULL DEFAULT 0,
  company_id BINARY(16) NOT NULL,
  PRIMARY KEY (department_id),
  UNIQUE KEY uk_department_company_name (company_id, dept_name),
  CONSTRAINT fk_department_company FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS EMPLOYEE (
  user_id BINARY(16) NOT NULL,
  address VARCHAR(255),
  days_employed INT,
  designation VARCHAR(255) NOT NULL,
  hired_on DATE,
  hourly_rate DOUBLE,
  phone_number VARCHAR(11),
  salary DOUBLE,
  status VARCHAR(40),
  working_hours DOUBLE,
  company_id BINARY(16) NOT NULL,
  department_id BINARY(16) NOT NULL,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_employee_user FOREIGN KEY (user_id) REFERENCES USER_TABLE(user_id) ON DELETE CASCADE,
  CONSTRAINT fk_employee_company FOREIGN KEY (company_id) REFERENCES COMPANY(company_id),
  CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES DEPARTMENT(department_id)
) ENGINE=InnoDB;

-- This BCrypt hash is for the demo-only password "password".
INSERT INTO USER_TABLE (user_id, email, name, password, role, username) VALUES
  (UUID_TO_BIN('10000000-0000-4000-8000-000000000001'), 'admin@northstar.demo', 'Demo Administrator', '$2a$10$w/BzpV16/8qqZnQ.RmEeHO4khwwznGN2JWyFtPU2/HHp9p3Ap1sG2', 'ADMIN', 'admin'),
  (UUID_TO_BIN('10000000-0000-4000-8000-000000000002'), 'manager@northstar.demo', 'Demo Manager', '$2a$10$w/BzpV16/8qqZnQ.RmEeHO4khwwznGN2JWyFtPU2/HHp9p3Ap1sG2', 'MANAGER', 'manager'),
  (UUID_TO_BIN('20000000-0000-4000-8000-000000000001'), 'maya.chen@northstar.demo', 'Maya Chen', '$2a$10$w/BzpV16/8qqZnQ.RmEeHO4khwwznGN2JWyFtPU2/HHp9p3Ap1sG2', 'EMPLOYEE', 'mayachen'),
  (UUID_TO_BIN('20000000-0000-4000-8000-000000000002'), 'omar.hassan@northstar.demo', 'Omar Hassan', '$2a$10$w/BzpV16/8qqZnQ.RmEeHO4khwwznGN2JWyFtPU2/HHp9p3Ap1sG2', 'EMPLOYEE', 'omarhassan'),
  (UUID_TO_BIN('20000000-0000-4000-8000-000000000003'), 'lina.farouk@northstar.demo', 'Lina Farouk', '$2a$10$w/BzpV16/8qqZnQ.RmEeHO4khwwznGN2JWyFtPU2/HHp9p3Ap1sG2', 'EMPLOYEE', 'linafarouk')
ON DUPLICATE KEY UPDATE email = VALUES(email), name = VALUES(name), role = VALUES(role), username = VALUES(username);

INSERT INTO COMPANY (company_id, company_name, number_of_departments, number_of_employees) VALUES
  (UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), 'Northstar Studio', 3, 3)
ON DUPLICATE KEY UPDATE company_name = VALUES(company_name), number_of_departments = VALUES(number_of_departments), number_of_employees = VALUES(number_of_employees);

INSERT INTO COMPANY_MEMBERSHIP (membership_id, active, membership_role, company_id, user_id) VALUES
  (UUID_TO_BIN('50000000-0000-4000-8000-000000000001'), TRUE, 'OWNER', UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('10000000-0000-4000-8000-000000000001')),
  (UUID_TO_BIN('50000000-0000-4000-8000-000000000002'), TRUE, 'HR_ADMIN', UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('10000000-0000-4000-8000-000000000002')),
  (UUID_TO_BIN('50000000-0000-4000-8000-000000000003'), TRUE, 'EMPLOYEE', UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('20000000-0000-4000-8000-000000000001')),
  (UUID_TO_BIN('50000000-0000-4000-8000-000000000004'), TRUE, 'EMPLOYEE', UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('20000000-0000-4000-8000-000000000002')),
  (UUID_TO_BIN('50000000-0000-4000-8000-000000000005'), TRUE, 'EMPLOYEE', UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('20000000-0000-4000-8000-000000000003'))
ON DUPLICATE KEY UPDATE active = VALUES(active), membership_role = VALUES(membership_role);

INSERT INTO DEPARTMENT (department_id, dept_name, number_of_employees, company_id) VALUES
  (UUID_TO_BIN('40000000-0000-4000-8000-000000000001'), 'Engineering', 2, UUID_TO_BIN('30000000-0000-4000-8000-000000000001')),
  (UUID_TO_BIN('40000000-0000-4000-8000-000000000002'), 'People & Culture', 1, UUID_TO_BIN('30000000-0000-4000-8000-000000000001')),
  (UUID_TO_BIN('40000000-0000-4000-8000-000000000003'), 'Operations', 0, UUID_TO_BIN('30000000-0000-4000-8000-000000000001'))
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name), number_of_employees = VALUES(number_of_employees), company_id = VALUES(company_id);

INSERT INTO EMPLOYEE (user_id, address, days_employed, designation, hired_on, hourly_rate, phone_number, salary, status, working_hours, company_id, department_id) VALUES
  (UUID_TO_BIN('20000000-0000-4000-8000-000000000001'), 'Maadi, Cairo', DATEDIFF(CURRENT_DATE, '2023-06-12'), 'Senior Software Engineer', '2023-06-12', 22.50, '01012345678', 900.00, 'Hired', 40, UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('40000000-0000-4000-8000-000000000001')),
  (UUID_TO_BIN('20000000-0000-4000-8000-000000000002'), 'Dokki, Giza', DATEDIFF(CURRENT_DATE, '2024-02-05'), 'Product Designer', '2024-02-05', 18.00, '01123456789', 720.00, 'Hired', 40, UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('40000000-0000-4000-8000-000000000001')),
  (UUID_TO_BIN('20000000-0000-4000-8000-000000000003'), 'Heliopolis, Cairo', DATEDIFF(CURRENT_DATE, '2024-09-16'), 'People Operations Specialist', '2024-09-16', 15.00, '01234567890', 600.00, 'Hired', 40, UUID_TO_BIN('30000000-0000-4000-8000-000000000001'), UUID_TO_BIN('40000000-0000-4000-8000-000000000002'))
ON DUPLICATE KEY UPDATE address = VALUES(address), designation = VALUES(designation), hired_on = VALUES(hired_on),
  hourly_rate = VALUES(hourly_rate), phone_number = VALUES(phone_number), salary = VALUES(salary), status = VALUES(status),
  working_hours = VALUES(working_hours), company_id = VALUES(company_id), department_id = VALUES(department_id);

SELECT company_name, number_of_departments, number_of_employees FROM COMPANY;
SELECT username, role, email FROM USER_TABLE ORDER BY role, username;
