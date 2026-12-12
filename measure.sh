#!/bin/bash
cs166_psql ProjectInv < createTables.sql
cs166_psql ProjectInv < loadData.sql
psql -h localhost -p $PGPORT ProjectInv -c "ANALYZE;"
sleep 5

# The two queries used for the EXPLAIN ANALYZE comparison (Query 1 and Query 2 in queries.sql)
QUERY1="SELECT po.id, po.order_date, po.status, s.name AS supplier, w.name AS warehouse
FROM PURCHASEORDER po
JOIN SUPPLIER s ON s.id = po.sid
JOIN WAREHOUSE w ON w.id = po.wid
WHERE po.status IN ('Pending', 'Ordered')
ORDER BY po.order_date;"

QUERY2="SELECT w.name AS warehouse, COUNT(*) AS products_stored, SUM(s.qty_on_hand) AS total_units
FROM WAREHOUSE w
JOIN STORAGE s ON s.wid = w.id
GROUP BY w.id, w.name;"

explain_plans() {
   echo "----- Query 1: open purchase orders -----"
   psql -h localhost -p $PGPORT ProjectInv -c "EXPLAIN ANALYZE $QUERY1"
   echo "----- Query 2: units per warehouse -----"
   psql -h localhost -p $PGPORT ProjectInv -c "EXPLAIN ANALYZE $QUERY2"
}

echo "==========================================================="
echo "Query time without indexes"
echo "==========================================================="
cat <(echo '\timing') queries.sql | psql -h localhost -p $PGPORT ProjectInv | grep Time | awk -F "Time" '{print "Query" FNR $2;}'

echo "==========================================================="
echo "EXPLAIN ANALYZE without indexes"
echo "==========================================================="
explain_plans

psql -h localhost -p $PGPORT ProjectInv < create-indexes.sql > /dev/null

echo "==========================================================="
echo "Query time with indexes"
echo "==========================================================="
cat <(echo '\timing') queries.sql | psql -h localhost -p $PGPORT ProjectInv | grep Time | awk -F "Time" '{print "Query" FNR $2;}'

echo "==========================================================="
echo "EXPLAIN ANALYZE with indexes"
echo "==========================================================="
explain_plans