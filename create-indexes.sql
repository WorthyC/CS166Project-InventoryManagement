DROP INDEX IF EXISTS idx_po_status;
DROP INDEX IF EXISTS idx_storage_wid;
DROP INDEX IF EXISTS idx_po_sid;

-- Indexes for Performance Analysis
-- Each one is on a column that a query filters or joins on and that no primary key starts with.

-- Query 1: filters on status, so it allows the Postgres to skip rows that don't match.
CREATE INDEX idx_po_status ON PURCHASEORDER (status);

-- Query 2: groups by wid;
-- The primary key starts with pid so it can't find one warehouse's rows. So the index on wid can.
CREATE INDEX idx_storage_wid ON STORAGE (wid);

-- Query 5: joins on sid; foreign keys are not indexed automatically.
CREATE INDEX idx_po_sid ON PURCHASEORDER (sid);