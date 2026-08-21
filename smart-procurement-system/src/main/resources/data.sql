-- Seed Data for Smart Procurement & Vendor Management System

-- 1. Users (BCrypt encrypted passwords for 'password123')
INSERT INTO users (id, name, email, password, role, created_at, updated_at) VALUES 
(1, 'System Admin', 'admin@procurement.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xD0m1bC.BwL4jPjO', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Jane Officer', 'officer@procurement.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xD0m1bC.BwL4jPjO', 'PROCUREMENT_OFFICER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Sarah Approver', 'approver@procurement.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xD0m1bC.BwL4jPjO', 'APPROVER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Vendor Representative', 'vendor@nexusit.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xD0m1bC.BwL4jPjO', 'VENDOR', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 2. Products / Items
INSERT INTO products (id, name, category, unit, description, created_at, updated_at) VALUES 
(1, 'Dell Latitude 7440 Laptop', 'IT Hardware', 'PCS', 'High performance enterprise laptop, 32GB RAM, 1TB SSD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Cisco Catalyst 9300 Switch', 'IT Hardware', 'PCS', '24-Port Managed Network Switch', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Ergonomic Mesh Office Chair', 'Office Furniture', 'PCS', 'High-back mesh chair with lumbar support', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Logitech MX Master 3S Mouse', 'IT Accessories', 'PCS', 'Wireless ergonomic mouse', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 3. Vendors
INSERT INTO vendors (id, company_name, gst_number, category, contact_person, email, phone, address, status, rating, registered_date, created_at, updated_at) VALUES 
(1, 'Nexus IT Hardware Solutions', '27ABCDE1234F1Z5', 'IT Hardware', 'Michael Scott', 'sales@nexusit.com', '+919999888877', '456 Cyber City, Pune', 'APPROVED', 4.80, '2026-08-01', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Acme Global Tech Pvt Ltd', '22AAAAA0000A1Z5', 'IT Services', 'Alice Smith', 'alice@acmeglobal.com', '+919876543210', '789 Silicon Valley, Bangalore', 'PENDING', 0.00, '2026-08-15', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Vanguard Office Supplies', '33BBBBB1111B2Z6', 'Office Supplies', 'Robert Johnson', 'contact@vanguard.com', '+919123456789', '12 Industrial Estate, Mumbai', 'BLACKLISTED', 2.10, '2026-06-10', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 4. Purchase Requisitions
INSERT INTO purchase_requisitions (id, requested_by_id, department, product_id, quantity, required_date, status, approver_id, created_date, created_at, updated_at) VALUES 
(1, 2, 'Engineering', 1, 10.0, '2026-09-01', 'APPROVED', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 'IT Infrastructure', 2, 2.0, '2026-09-15', 'SUBMITTED', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 5. Purchase Orders
INSERT INTO purchase_orders (id, po_number, vendor_id, requisition_id, total_amount, status, delivery_date, payment_terms, created_at, updated_at) VALUES 
(1, 'PO-2026-0001', 1, 1, 15000.00, 'SENT', '2026-09-15', 'Net 30 Days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 6. Purchase Order Items
INSERT INTO purchase_order_items (id, purchase_order_id, product_id, quantity, unit_price, total_price, created_at, updated_at) VALUES 
(1, 1, 1, 10.0, 1500.00, 15000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 7. Contracts
INSERT INTO contracts (id, vendor_id, contract_number, start_date, end_date, terms, renewal_status, created_at, updated_at) VALUES 
(1, 1, 'CNT-2026-001', '2026-01-01', '2026-12-31', 'Annual Hardware Maintenance SLA Agreement (99.9% uptime requirement)', 'RENEWED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 8. Vendor Evaluations
INSERT INTO vendor_evaluations (id, vendor_id, quality_score, delivery_score, price_score, overall_score, evaluation_date, remarks, created_at, updated_at) VALUES 
(1, 1, 4.8, 4.5, 4.2, 4.55, '2026-08-20', 'Consistently delivers high quality products on schedule.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
