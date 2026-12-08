#!/bin/bash
cs166_psql ProjectInv < createTables.sql
cs166_psql ProjectInv < loadData.sql
sleep 5

echo "Query time without indexes"
cat <(echo '\timing') queries.sql | psql -h localhost -p $PGPORT ProjectInv | grep '^Time:' | awk -F "Time" '{print "Query " FNR $2;}'

psql -h localhost -p $PGPORT ProjectInv < create-indexes.sql > /dev/null

echo "Query time with indexes"
cat <(echo '\timing') queries.sql | psql -h localhost -p $PGPORT ProjectInv | grep '^Time:' | awk -F "Time" '{print "Query " FNR $2;}'