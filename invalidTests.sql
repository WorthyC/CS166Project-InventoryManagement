-- Every statement below is EXPECTED TO FAIL:
\echo '1. CHECK violation: negative unit_cost (negative_unit_cost)'
INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid)
VALUES (405, 'XX-0001', 'Bad Cost Product', 'Acme', -5, 10, 1);

\echo ' '
\echo '2. CHECK violation: negative reorder_threshold (negative_reorder)'
INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid)
VALUES (406, 'XX-0002', 'Bad Threshold Product', 'Acme', 5, -1, 1);

\echo ' '
\echo '3. CHECK violation: negative qty_on_hand (negative_qty)'
INSERT INTO STORAGE (pid, wid, aisle, shelf, qty_on_hand)
VALUES (403, 1, 'D', '1', -5);

\echo ' '
\echo '4. PRIMARY KEY violation: duplicate product id'
INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid)
VALUES (401, 'DUP-0001', 'Duplicate Id', 'Acme', 5, 10, 1);

\echo ' '
\echo '5. PRIMARY KEY violation: duplicate (pid, wid) in STORAGE'
INSERT INTO STORAGE (pid, wid, aisle, shelf, qty_on_hand)
VALUES (401, 1, 'Z', '9', 10);

\echo ' '
\echo '6. FOREIGN KEY violation: product references nonexistent category'
INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid)
VALUES (90001, 'XX-0003', 'Orphan Product', 'Acme', 5, 10, 999);

\echo ' '
\echo '7. FOREIGN KEY violation: purchase order references nonexistent supplier'
INSERT INTO PURCHASEORDER (id, order_date, expected_date, received_date, status, sid, wid)
VALUES (90001, '2026-12-01', NULL, NULL, 'Pending', 999, 1);

\echo ' '
\echo '8. NOT NULL violation: supplier without email'
INSERT INTO SUPPLIER (id, name, contact_name, email, phone)
VALUES (505, 'No Email Co', NULL, NULL, NULL);

\echo ' '
\echo '9. FOREIGN KEY violation on DELETE: product still referenced'
DELETE FROM PRODUCT WHERE id = 401;

\echo ' '
\echo '10. FOREIGN KEY violation on DELETE: supplier still referenced'
DELETE FROM SUPPLIER WHERE id = 502;

\echo ' '
\echo '11. Failed transaction rolls back (PO 1004 must still exist afterward)'
BEGIN;
DELETE FROM POCONTAINS WHERE po_id = 1004;
DELETE FROM SUPPLIER WHERE id = 502;   -- fails: supplier 502 is still referenced by purchase orders
ROLLBACK;
SELECT COUNT(*) AS po_1004_line_items_after_rollback FROM POCONTAINS WHERE po_id = 1004;

\echo ' '
\echo '12. UNIQUE violation: duplicate product SKU (unique_sku)'
INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid)
VALUES (90002, 'CB-1001', 'Same SKU As Blank Circuit Board', 'Acme', 5, 10, 1);

\echo ' '
\echo '13. UNIQUE violation: duplicate supplier email (unique_supplier_email)'
INSERT INTO SUPPLIER (id, name, contact_name, email, phone)
VALUES (90001, 'Copycat Components', NULL, 'sales501@example.com', NULL);