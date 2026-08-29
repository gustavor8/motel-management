-- Flyway Migration V3: Hibernate Envers Audit Tables

-- Revision info table storing user identification
CREATE TABLE revinfo (
    rev BIGSERIAL PRIMARY KEY,
    revtstmp BIGINT,
    username VARCHAR(100)
);

-- Products audit table
CREATE TABLE products_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    name VARCHAR(150),
    description VARCHAR(500),
    price NUMERIC(10, 2),
    stock_quantity INTEGER,
    minimum_stock INTEGER,
    active BOOLEAN,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_products_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Suite Types audit table
CREATE TABLE suite_types_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    code VARCHAR(50),
    description VARCHAR(255),
    active BOOLEAN,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_suite_types_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Suite Statuses audit table
CREATE TABLE suite_statuses_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    code VARCHAR(50),
    description VARCHAR(255),
    active BOOLEAN,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_suite_statuses_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Suites audit table
CREATE TABLE suites_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    number INTEGER,
    type_id BIGINT,
    hourly_rate NUMERIC(10, 2),
    overnight_rate NUMERIC(10, 2),
    status_id BIGINT,
    description VARCHAR(500),
    active BOOLEAN,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_suites_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Roles audit table
CREATE TABLE roles_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    name VARCHAR(50),
    description VARCHAR(255),
    active BOOLEAN,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_roles_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Employees audit table
CREATE TABLE employees_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    name VARCHAR(150),
    username VARCHAR(100),
    password VARCHAR(255),
    active BOOLEAN,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_employees_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Employee Roles Join Audit Table
CREATE TABLE employee_roles_aud (
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    employee_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (employee_id, role_id, rev),
    CONSTRAINT fk_employee_roles_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Shift Statuses audit table
CREATE TABLE shift_statuses_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    code VARCHAR(50),
    description VARCHAR(255),
    active BOOLEAN,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_shift_statuses_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Shifts audit table
CREATE TABLE shifts_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    start_date_time TIMESTAMP,
    end_date_time TIMESTAMP,
    employee_id BIGINT,
    status_id BIGINT,
    notes VARCHAR(500),
    expected_balance NUMERIC(10, 2),
    declared_balance NUMERIC(10, 2),
    balance_difference NUMERIC(10, 2),
    active BOOLEAN,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_shifts_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Rental Statuses audit table
CREATE TABLE rental_statuses_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    code VARCHAR(50),
    description VARCHAR(255),
    active BOOLEAN,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_rental_statuses_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Rentals audit table
CREATE TABLE rentals_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    suite_id BIGINT,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    rented_by_id BIGINT,
    closed_by_id BIGINT,
    shift_id BIGINT,
    closing_shift_id BIGINT,
    base_rate_at_start NUMERIC(10, 2),
    discount_amount NUMERIC(10, 2),
    rental_type VARCHAR(20),
    total_value NUMERIC(10, 2),
    status_id BIGINT,
    active BOOLEAN,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_rentals_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Consumptions audit table
CREATE TABLE consumptions_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    rental_id BIGINT,
    total_value NUMERIC(10, 2),
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_consumptions_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Consumption Items audit table
CREATE TABLE consumption_items_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    consumption_id BIGINT,
    product_id BIGINT,
    quantity INTEGER,
    unit_price NUMERIC(10, 2),
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_consumption_items_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Movement Types audit table
CREATE TABLE movement_types_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    code VARCHAR(50),
    description VARCHAR(255),
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_movement_types_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);

-- Stock Movements audit table
CREATE TABLE stock_movements_aud (
    id BIGINT NOT NULL,
    rev BIGINT NOT NULL,
    revtype SMALLINT NOT NULL,
    product_id BIGINT,
    type_id BIGINT,
    quantity INTEGER,
    reason VARCHAR(500),
    employee_id BIGINT,
    date_time TIMESTAMP,
    active BOOLEAN,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_stock_movements_aud_revinfo FOREIGN KEY (rev) REFERENCES revinfo (rev)
);
