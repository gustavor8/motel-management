-- Flyway Migration V2: Seed Data for Lookup Tables and Default Admin User

-- Seed Roles
INSERT INTO roles (name, description) VALUES
('ADMIN', 'System administrator with full access'),
('MANAGER', 'Motel manager with operational and inventory access'),
('RECEPTIONIST', 'Front desk receptionist managing rentals and sales');

-- Seed Suite Types
INSERT INTO suite_types (code, description) VALUES
('STANDARD', 'Standard Suite with basic amenities'),
('LUXURY', 'Luxury Suite with hydromassage bath'),
('PREMIUM', 'Premium Suite with sauna and private pool');

-- Seed Suite Statuses
INSERT INTO suite_statuses (code, description) VALUES
('AVAILABLE', 'Suite is ready for rental'),
('OCCUPIED', 'Suite is currently occupied'),
('CLEANING', 'Suite requires cleaning/sanitization'),
('MAINTENANCE', 'Suite is out of service for maintenance');

-- Seed Shift Statuses
INSERT INTO shift_statuses (code, description) VALUES
('OPEN', 'Shift is currently active'),
('CLOSED', 'Shift has been finalized');

-- Seed Rental Statuses
INSERT INTO rental_statuses (code, description) VALUES
('IN_PROGRESS', 'Rental is currently ongoing'),
('FINISHED', 'Rental has been completed and paid'),
('CANCELLED', 'Rental was cancelled');

-- Seed Stock Movement Types
INSERT INTO movement_types (code, description) VALUES
('ENTRY', 'Inventory entry or purchase receipt'),
('EXIT', 'Inventory exit or sale');

-- Seed Default Admin Employee (Password: admin123 -> BCrypt encrypted)
INSERT INTO employees (name, username, password, active) VALUES
('System Administrator', 'admin', '$2a$12$K1r.mZ8sR2lY7E/D0h9Z/.bU2R8fVb6lO1zXwE9pY3qZ4gW5vK1SO', TRUE);

-- Assign ADMIN role to default admin employee
INSERT INTO employee_roles (employee_id, role_id) VALUES
((SELECT id FROM employees WHERE username = 'admin'), (SELECT id FROM roles WHERE name = 'ADMIN'));
