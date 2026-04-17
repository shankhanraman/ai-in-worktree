-- Companies (explicit IDs for deterministic employee foreign keys)
INSERT INTO company (id, name, industry, location, founded_year) VALUES (1, 'TechCorp', 'Technology', 'San Francisco', 2005) ON CONFLICT (name) DO NOTHING;
INSERT INTO company (id, name, industry, location, founded_year) VALUES (2, 'FinanceHub', 'Finance', 'New York', 1998) ON CONFLICT (name) DO NOTHING;
INSERT INTO company (id, name, industry, location, founded_year) VALUES (3, 'HealthPlus', 'Healthcare', 'Boston', 2010) ON CONFLICT (name) DO NOTHING;
INSERT INTO company (id, name, industry, location, founded_year) VALUES (4, 'EduWorld', 'Education', 'Chicago', 2015) ON CONFLICT (name) DO NOTHING;
INSERT INTO company (id, name, industry, location, founded_year) VALUES (5, 'GreenEnergy', 'Energy', 'Austin', 2012) ON CONFLICT (name) DO NOTHING;

-- Sync BIGSERIAL sequence with explicit IDs
SELECT setval('company_id_seq', (SELECT MAX(id) FROM company));

-- Employees: HIGH salary (> 100000) -- at least 5
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Alice Johnson', 'alice.johnson@techcorp.com', 'Engineering Manager', 150000.00, 1) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Bob Williams', 'bob.williams@financehub.com', 'Senior Analyst', 120000.00, 2) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Carol Martinez', 'carol.martinez@healthplus.com', 'Chief Medical Officer', 200000.00, 3) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('David Lee', 'david.lee@eduworld.com', 'VP of Education', 110000.00, 4) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Eva Brown', 'eva.brown@greenenergy.com', 'Director of Operations', 130000.00, 5) ON CONFLICT (email) DO NOTHING;

-- Employees: MEDIUM salary (50000 to 100000, inclusive) -- at least 5
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Frank Davis', 'frank.davis@techcorp.com', 'Software Engineer', 90000.00, 1) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Grace Wilson', 'grace.wilson@financehub.com', 'Financial Analyst', 75000.00, 2) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Henry Moore', 'henry.moore@healthplus.com', 'Registered Nurse', 65000.00, 3) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Isla Taylor', 'isla.taylor@eduworld.com', 'Senior Teacher', 100000.00, 4) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Jack Anderson', 'jack.anderson@greenenergy.com', 'Energy Consultant', 50000.00, 5) ON CONFLICT (email) DO NOTHING;

-- Employees: LOW salary (< 50000) -- at least 5
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Karen Thomas', 'karen.thomas@techcorp.com', 'Junior Developer', 45000.00, 1) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Liam Jackson', 'liam.jackson@financehub.com', 'Data Entry Clerk', 35000.00, 2) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Mia White', 'mia.white@healthplus.com', 'Medical Assistant', 40000.00, 3) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Noah Harris', 'noah.harris@eduworld.com', 'Teaching Assistant', 32000.00, 4) ON CONFLICT (email) DO NOTHING;
INSERT INTO employee (name, email, designation, salary, company_id) VALUES ('Olivia Clark', 'olivia.clark@greenenergy.com', 'Field Technician', 42000.00, 5) ON CONFLICT (email) DO NOTHING;
