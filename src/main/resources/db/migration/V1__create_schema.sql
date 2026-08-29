-- Flyway Migration V1: Complete Core Database Schema

-- 1. Suite Types Lookup Table
CREATE TABLE suite_types (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 2. Suite Statuses Lookup Table
CREATE TABLE suite_statuses (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 3. Suites Table
CREATE TABLE suites (
    id BIGSERIAL PRIMARY KEY,
    number INTEGER NOT NULL UNIQUE,
    type_id BIGINT NOT NULL REFERENCES suite_types(id),
    hourly_rate NUMERIC(10, 2) NOT NULL,
    overnight_rate NUMERIC(10, 2) NOT NULL,
    status_id BIGINT NOT NULL REFERENCES suite_statuses(id),
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- 4. Products Table (Minibar / Kitchen Inventory)
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    price NUMERIC(10, 2) NOT NULL,
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    minimum_stock INTEGER NOT NULL DEFAULT 5,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- 5. Roles Table
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- 6. Employees Table
CREATE TABLE employees (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- 7. Employee Roles Join Table
CREATE TABLE employee_roles (
    employee_id BIGINT NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (employee_id, role_id)
);

-- 8. Shift Statuses Lookup Table
CREATE TABLE shift_statuses (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 9. Shifts Table
CREATE TABLE shifts (
    id BIGSERIAL PRIMARY KEY,
    start_date_time TIMESTAMP NOT NULL,
    end_date_time TIMESTAMP,
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    status_id BIGINT NOT NULL REFERENCES shift_statuses(id),
    notes VARCHAR(500),
    expected_balance NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    declared_balance NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    balance_difference NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- 10. Rental Statuses Lookup Table
CREATE TABLE rental_statuses (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 11. Rentals Table
CREATE TABLE rentals (
    id BIGSERIAL PRIMARY KEY,
    suite_id BIGINT NOT NULL REFERENCES suites(id),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    rented_by_id BIGINT NOT NULL REFERENCES employees(id),
    closed_by_id BIGINT REFERENCES employees(id),
    shift_id BIGINT NOT NULL REFERENCES shifts(id),
    closing_shift_id BIGINT REFERENCES shifts(id),
    base_rate_at_start NUMERIC(10, 2) NOT NULL,
    discount_amount NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    rental_type VARCHAR(20) NOT NULL DEFAULT 'HOURLY',
    total_value NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    status_id BIGINT NOT NULL REFERENCES rental_statuses(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- 12. Consumptions Table
CREATE TABLE consumptions (
    id BIGSERIAL PRIMARY KEY,
    rental_id BIGINT NOT NULL UNIQUE REFERENCES rentals(id) ON DELETE CASCADE,
    total_value NUMERIC(10, 2) NOT NULL DEFAULT 0.00
);

-- 13. Consumption Items Table
CREATE TABLE consumption_items (
    id BIGSERIAL PRIMARY KEY,
    consumption_id BIGINT NOT NULL REFERENCES consumptions(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id),
    quantity INTEGER NOT NULL,
    unit_price NUMERIC(10, 2) NOT NULL
);

-- 14. Stock Movement Types Lookup Table
CREATE TABLE movement_types (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL
);

-- 15. Stock Movements Audit Table
CREATE TABLE stock_movements (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES products(id),
    type_id BIGINT NOT NULL REFERENCES movement_types(id),
    quantity INTEGER NOT NULL,
    reason VARCHAR(500),
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    date_time TIMESTAMP NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);
