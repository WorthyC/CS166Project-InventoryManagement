#! /bin/bash
# Creates the project database, builds the tables, and loads the sample data.
# Run AFTER start_db.sh. Safe to re-run: createTables.sql drops and recreates tables.
# Usage: ./create_db.sh [--with-tests]

DB_NAME="ProjectInv"   # must match the name used in compile.sh

echo "creating db named ... "$DB_NAME
cs166_createdb $DB_NAME   # prints an error if it already exists; that is fine
cs166_db_status

echo "creating tables ..."
cs166_psql $DB_NAME < createTables.sql

# Un/comment below to run/stop sample data 
# echo "loading sample data ..."
# cs166_psql $DB_NAME < sampleData.sql

echo "loading data ..."
cs166_psql $DB_NAME < loadData.sql

# Only needed if you add large .csv/.dat files for the indexing analysis:
# cp -a *.dat $PGDATA/

if [ "$1" = "--with-tests" ]; then
    echo "=========================================================="
    echo "Running Invalid Data Tests (errors below are EXPECTED)"
    echo "=========================================================="
    cs166_psql $DB_NAME < invalidTests.sql
fi

echo "done. Run the app with: source compile.sh"