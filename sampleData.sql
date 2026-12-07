INSERT INTO CATEGORY (id, name, description) VALUES
    (1, 'Circuit Boards', 'Bare and assembled PCBs'),
    (2, 'Microcontrollers', 'Chips and sensor modules'),
    (3, 'Packaging', 'Bags, boxes and labels');

INSERT INTO SUPPLIER (id, name, contact_name, email, phone) VALUES
    (501, 'Cedar Components', 'Dana Cole', 'sales@cedar.example', '555-0101'),
    (502, 'Mesa Electronics', 'Raj Patel', 'orders@mesa.example', '555-0102'),
    (503, 'Harbor Packaging', 'Lena Ortiz', 'info@harbor.example', '555-0103'),
    (504, 'Delta Surplus', NULL, 'hello@delta.example', NULL);

INSERT INTO WAREHOUSE (id, name, address, city, state) VALUES
    (1, 'Main Warehouse', '100 Industrial Way', 'Riverside', 'CA'),
    (2, 'East Annex', '45 Commerce Dr', 'Ontario', 'CA'),
    (3, 'Overflow Depot', '9 Depot Rd', 'Reno', 'NV');

INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid) VALUES
    (401, 'CB-1001', 'Blank Circuit Board', 'Acme', 5, 50, 1),
    (402, 'MC-2001', 'Controller Chip', 'Nexa', 12, 40, 2),
    (403, 'PK-3001', 'Anti-Static Bag', 'ClearPack', 1, 200, 3),
    (404, 'MC-2002', 'Sensor Module', 'Nexa', 18, 25, 2);

-- Negative Cost to test constraint
INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid) VALUES
    (405, 'XX-0001', 'Bad Cost Product', 'Acme', -5, 10, 1);
    

INSERT INTO SUPPLIERPRODUCT (sid, pid, supplier_price, lead_time_days) VALUES
    (501, 401, 4, 7),
    (502, 401, 5, 5),
    (502, 402, 11, 10),
    (502, 404, 16, 14),
    (503, 403, 1, 3);

INSERT INTO PURCHASEORDER (id, order_date, expected_date, received_date, status, sid, wid) VALUES
    (1001, '2026-11-01', '2026-11-08', '2026-11-07', 'Received', 501, 1),
    (1002, '2026-11-10', '2026-11-20', '2026-11-18', 'Partially Received', 502, 1),
    (1003, '2026-11-15', '2026-11-25', NULL, 'Ordered', 503, 2),
    (1004, '2026-11-17', NULL, NULL, 'Pending', 502, 2);

INSERT INTO POCONTAINS (po_id, pid, qty_ordered, qty_received, unit_price) VALUES
    (1001, 401, 100, 100, 4),
    (1002, 402, 50, 30, 11),
    (1002, 404, 20, 20, 16),
    (1003, 403, 500, 0, 1),
    (1004, 402, 40, 0, 12);

INSERT INTO STORAGE (pid, wid, aisle, shelf, qty_on_hand) VALUES
    (401, 1, 'A', '3', 120),
    (401, 2, 'B', '1', 30),
    (402, 1, 'A', '5', 22),
    (403, 2, 'B', '4', 350),
    (404, 1, 'C', '2', 10);

-- Negative Quantity to test constraint
INSERT INTO STORAGE (pid, wid, aisle, shelf, qty_on_hand) VALUES
    (403, 1, 'D', '1', -5);

INSERT INTO STOCKAUDIT (id, audit_date, status, wid) VALUES
    (901, '2026-11-05', 'Completed', 1),
    (902, '2026-11-18', 'In Progress', 2),
    (903, '2026-12-01', 'Scheduled', 1);

INSERT INTO AUDITCOUNT (a_id, pid, system_qty, counted_qty) VALUES
    (901, 401, 120, 120),
    (901, 402, 25, 22),
    (901, 404, 10, 12),
    (902, 403, 350, 348);