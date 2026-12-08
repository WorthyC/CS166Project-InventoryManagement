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