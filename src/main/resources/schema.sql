CREATE TABLE IF NOT EXISTS company (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    industry VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL,
    founded_year INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS employee (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    designation VARCHAR(255) NOT NULL,
    salary DECIMAL(19,2) NOT NULL,
    company_id BIGINT NOT NULL,
    CONSTRAINT fk_employee_company FOREIGN KEY (company_id) REFERENCES company(id)
);
