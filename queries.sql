-- (join): open purchase orders with their supplier and warehouse
SELECT po.id, po.order_date, po.status, s.name AS supplier, w.name AS warehouse
FROM PURCHASEORDER po
JOIN SUPPLIER s ON s.id = po.sid
JOIN WAREHOUSE w ON w.id = po.wid
WHERE po.status IN ('Pending', 'Ordered')
ORDER BY po.order_date;

-- (aggregate): number of products and total units stored in each warehouse
SELECT w.name AS warehouse, COUNT(*) AS products_stored, SUM(s.qty_on_hand) AS total_units
FROM WAREHOUSE w
JOIN STORAGE s ON s.wid = w.id
GROUP BY w.id, w.name;

-- (subquery): products whose total stock across all warehouses is below their reorder threshold
SELECT id, sku, name, reorder_threshold
FROM PRODUCT
WHERE reorder_threshold > (SELECT SUM(qty_on_hand) FROM STORAGE WHERE STORAGE.pid = PRODUCT.id)
ORDER BY id
LIMIT 100;

-- (all related records): purchase orders where every line item was received in full
SELECT id, order_date, status
FROM PURCHASEORDER po
WHERE NOT EXISTS (SELECT 1 FROM POCONTAINS WHERE po_id = po.id AND qty_received < qty_ordered)
ORDER BY id;

-- (ranking): top 5 suppliers by total value ordered
SELECT s.name AS supplier, SUM(pc.qty_ordered * pc.unit_price) AS total_spend
FROM SUPPLIER s
JOIN PURCHASEORDER po ON po.sid = s.id
JOIN POCONTAINS pc ON pc.po_id = po.id
GROUP BY s.id, s.name
ORDER BY total_spend DESC
LIMIT 5;

-- (audit): per warehouse, how many audit counts disagreed with the system quantity, and the net difference in units
SELECT w.name AS warehouse, COUNT(*) AS total_mismatch, SUM(ac.counted_qty - ac.system_qty) AS difference_in_stock
FROM STOCKAUDIT sa
JOIN WAREHOUSE w ON w.id = sa.wid
JOIN AUDITCOUNT ac ON ac.a_id = sa.id
WHERE NOT (ac.counted_qty = ac.system_qty)
GROUP BY w.id, w.name
ORDER BY total_mismatch DESC;