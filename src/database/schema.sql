-- DATABASE SCHEMA & INITIALIZATION
-- ==========================================

-- 1. CLEANUP OLD VIEWS
DROP VIEW IF EXISTS employee_full_details;
DROP VIEW IF EXISTS employee_basic_details;
DROP VIEW IF EXISTS active_employee_salaries;
DROP VIEW IF EXISTS employee_payment_summary;

-- 2. TABLES
CREATE TABLE IF NOT EXISTS employee (
                                        employee_id int(11) NOT NULL AUTO_INCREMENT,
                                        first_name varchar(50) NOT NULL,
                                        last_name varchar(50) NOT NULL,
                                        phone varchar(20) DEFAULT NULL,
                                        address varchar(200) DEFAULT NULL,
                                        bank_account_number varchar(34) NOT NULL,
                                        bank_name varchar(100) NOT NULL,
                                        marital_status enum('single','married') NOT NULL DEFAULT 'single',
                                        start_date date NOT NULL,
                                        end_date date DEFAULT NULL,
                                        department varchar(100) NOT NULL,
                                        employment_type enum('permanent','contract') NOT NULL,
                                        staff_category enum('administrative','faculty') NOT NULL,
                                        is_active tinyint(1) DEFAULT 1,
                                        PRIMARY KEY (employee_id),
                                        KEY idx_employment_type (employment_type),
                                        KEY idx_staff_category (staff_category),
                                        KEY idx_is_active (is_active),
                                        KEY idx_name (last_name,first_name),
                                        CONSTRAINT chk_dates CHECK (end_date is null or end_date >= start_date),
                                        CONSTRAINT chk_start_day CHECK (dayofmonth(start_date) = 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS child (
                                     child_id int(11) NOT NULL AUTO_INCREMENT,
                                     employee_id int(11) NOT NULL,
                                     birth_date date NOT NULL,
                                     PRIMARY KEY (child_id),
                                     KEY idx_employee_children (employee_id),
                                     CONSTRAINT fk_child_employee FOREIGN KEY (employee_id) REFERENCES employee (employee_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS contract (
                                        contract_id int(11) NOT NULL AUTO_INCREMENT,
                                        employee_id int(11) NOT NULL,
                                        contract_start_date date NOT NULL,
                                        contract_end_date date NOT NULL,
                                        fixed_salary decimal(10,2) NOT NULL,
                                        is_active tinyint(1) DEFAULT 1,
                                        PRIMARY KEY (contract_id),
                                        KEY idx_employee_contract (employee_id),
                                        KEY idx_active_contracts (is_active,employee_id),
                                        CONSTRAINT fk_contract_employee FOREIGN KEY (employee_id) REFERENCES employee (employee_id) ON DELETE CASCADE ON UPDATE CASCADE,
                                        CONSTRAINT chk_contract_dates CHECK (contract_end_date > contract_start_date),
                                        CONSTRAINT chk_contract_start_day CHECK (dayofmonth(contract_start_date) = 1),
                                        CONSTRAINT chk_salary_positive CHECK (fixed_salary >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS payment (
                                       payment_id int(11) NOT NULL AUTO_INCREMENT,
                                       employee_id int(11) NOT NULL,
                                       payment_date date NOT NULL COMMENT 'Always last day of month',
                                       base_amount decimal(10,2) NOT NULL DEFAULT 0.00,
                                       years_service_bonus decimal(10,2) NOT NULL DEFAULT 0.00,
                                       family_allowance decimal(10,2) NOT NULL DEFAULT 0.00,
                                       special_allowance decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT 'Research or library',
                                       PRIMARY KEY (payment_id),
                                       KEY idx_employee_payments (employee_id,payment_date),
                                       KEY idx_payment_date (payment_date),
                                       CONSTRAINT fk_payment_employee FOREIGN KEY (employee_id) REFERENCES employee (employee_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Complete payment history';

CREATE TABLE IF NOT EXISTS salary_config (
                                             config_id int(11) NOT NULL AUTO_INCREMENT,
                                             staff_category enum('administrative','faculty') NOT NULL,
                                             employment_type enum('permanent','contract') NOT NULL,
                                             base_salary decimal(10,2) NOT NULL,
                                             research_allowance decimal(10,2) DEFAULT NULL,
                                             library_allowance decimal(10,2) DEFAULT NULL,
                                             effective_date date NOT NULL,
                                             is_current tinyint(1) DEFAULT 0,
                                             PRIMARY KEY (config_id),
                                             UNIQUE KEY idx_unique_current (staff_category,employment_type,is_current,effective_date),
                                             KEY idx_current_config (is_current,staff_category,employment_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. DEFAULT DATA (Only inserted if table is empty)
INSERT IGNORE INTO employee (employee_id, first_name, last_name, phone, address, bank_account_number, bank_name, marital_status, start_date, end_date, department, employment_type, staff_category, is_active) VALUES
                                                                                                                                                                                                                   (1,'Γιώργος','Παπαδόπουλος','2810-393536','Κνωσού 145, Ηράκλειο','GR1234567890123456789012345','Τράπεζα Πειραιώς','married','2020-01-01',NULL,'Οικονομικών Υπηρεσιών','permanent','administrative',1),
                                                                                                                                                                                                                   (2,'Μαρία','Ιωαννίδου','2810-393537','Εθνικής Αντιστάσεως 52, Ηράκλειο','GR9876543210987654321098765','Εθνική Τράπεζα','single','2024-09-01',NULL,'Τμήμα Επιστήμης Υπολογιστών','contract','faculty',1),
                                                                                                                                                                                                                   (3,'Νίκος','Καζαντζάκης','2810-393538','Ανδρόγεω 28, Ηράκλειο','GR1122334455667788990011223','Alpha Bank','married','2015-01-01',NULL,'Τμήμα Μαθηματικών','permanent','faculty',1);

INSERT IGNORE INTO child (child_id, employee_id, birth_date) VALUES
                                                                 (2,1,'2015-03-15'),(3,1,'2012-07-22'),(4,3,'2010-11-05');

INSERT IGNORE INTO contract (contract_id, employee_id, contract_start_date, contract_end_date, fixed_salary, is_active) VALUES
    (1,2,'2024-09-01','2025-08-31',2200.00,1);

INSERT IGNORE INTO salary_config (config_id, staff_category, employment_type, base_salary, research_allowance, library_allowance, effective_date, is_current) VALUES
                                                                                                                                                                  (1,'administrative','permanent',1200.00,NULL,NULL,'2025-01-01',1),
                                                                                                                                                                  (3,'administrative','contract',1000.00,NULL,NULL,'2025-01-01',1),
                                                                                                                                                                  (4,'faculty','permanent',1800.00,300.00,NULL,'2025-01-01',1),
                                                                                                                                                                  (5,'faculty','contract',1500.00,NULL,200.00,'2025-01-01',1);

-- 4. VIEWS (Always Re-created to ensure latest logic)

-- View A: Detailed info including salary config lookups
CREATE OR REPLACE VIEW employee_basic_details AS
SELECT
    e.employee_id, e.first_name, e.last_name,
    CONCAT(e.first_name, ' ', e.last_name) AS full_name,
    e.phone, e.address, e.bank_account_number, e.bank_name,
    e.marital_status, e.start_date, e.end_date,
    e.department, e.employment_type, e.staff_category, e.is_active,
    -- Count of Minor Children (<18)
    (SELECT COUNT(*) FROM child c WHERE c.employee_id = e.employee_id AND TIMESTAMPDIFF(YEAR, c.birth_date, CURDATE()) < 18) AS minor_children_count,
    -- Config Lookups
    (SELECT sc.base_salary FROM salary_config sc WHERE sc.is_current = 1 AND sc.staff_category = 'administrative' AND sc.employment_type = 'permanent' LIMIT 1) AS admin_base_salary,
    (SELECT sc.base_salary FROM salary_config sc WHERE sc.is_current = 1 AND sc.staff_category = 'faculty' AND sc.employment_type = 'permanent' LIMIT 1) AS academic_base_salary,
    (SELECT sc.research_allowance FROM salary_config sc WHERE sc.is_current = 1 AND sc.staff_category = 'faculty' AND sc.employment_type = 'permanent' LIMIT 1) AS research_allowance,
    (SELECT sc.library_allowance FROM salary_config sc WHERE sc.is_current = 1 AND sc.staff_category = 'faculty' AND sc.employment_type = 'contract' LIMIT 1) AS library_allowance,
    -- Contract Lookups
    (SELECT c.fixed_salary FROM contract c WHERE c.employee_id = e.employee_id AND c.is_active = 1 LIMIT 1) AS contract_monthly_salary,
    (SELECT c.contract_start_date FROM contract c WHERE c.employee_id = e.employee_id AND c.is_active = 1 LIMIT 1) AS contract_start_date,
    (SELECT c.contract_end_date FROM contract c WHERE c.employee_id = e.employee_id AND c.is_active = 1 LIMIT 1) AS contract_end_date
FROM employee e;

-- View B: Active salaries for calculation
CREATE OR REPLACE VIEW active_employee_salaries AS
SELECT e.employee_id, CONCAT(e.first_name, ' ', e.last_name) AS full_name,
       e.employment_type, e.staff_category, e.marital_status,
       sc.base_salary, COALESCE(sc.research_allowance, sc.library_allowance, 0) AS special_allowance
FROM employee e
         JOIN salary_config sc ON e.staff_category = sc.staff_category
    AND e.employment_type = sc.employment_type
    AND sc.is_current = 1
WHERE e.is_active = 1;

-- View C: Payment Summary (Handles NULLs with COALESCE)
CREATE OR REPLACE VIEW employee_payment_summary AS
SELECT
    e.employee_id,
    CONCAT(e.first_name, ' ', e.last_name) AS full_name,
    COUNT(p.payment_id) AS total_payments,
    -- Use COALESCE to show 0 instead of NULL if no payments exist
    MIN(p.base_amount + p.years_service_bonus + p.family_allowance + p.special_allowance) AS min_payment,
    MAX(p.base_amount + p.years_service_bonus + p.family_allowance + p.special_allowance) AS max_payment,
    AVG(p.base_amount + p.years_service_bonus + p.family_allowance + p.special_allowance) AS avg_payment,
    SUM(p.base_amount + p.years_service_bonus + p.family_allowance + p.special_allowance) AS total_paid,
    MAX(p.payment_date) AS last_payment_date
FROM employee e
         LEFT JOIN payment p ON e.employee_id = p.employee_id
GROUP BY e.employee_id, e.first_name, e.last_name;