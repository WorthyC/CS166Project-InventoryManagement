# CS 166 Project: Inventory Control System

Team: Chris Whall, Kevin Abraham

A text-based Java application (JDBC) on a PostgreSQL database that keeps track of products, suppliers, warehouses, purchase orders, stock levels and stock audits.

## Overview

The system tracks inventory and stock in warehouses and similar places that house goods. Management can see how much of a product is in stock and where it is shelved, follow incoming purchase orders, and find suppliers to restock low items. Its distinguishing feature is stock reconciliation: audits record the physical count next to the quantity the database expects, so discrepancies between the system and the shelves can be found.

**Intended users:** managers and the people in charge of shipments of goods between locations. They need the amount of stock of an item, its name and location, incoming orders and their dates, and the suppliers that sell items they need to restock.

## Data model

Six entities and eight relationships (ER model from Phase 1):

- **Entities:** Product, Category, Supplier, Warehouse, PurchaseOrder, StockAudit
- **Relationships:**
  - Category classifies Product (1:N)
  - Supplier supplies Product (M:N)
  - Product is stored in Warehouse (M:N)
  - Supplier receives PurchaseOrder (1:N)
  - PurchaseOrder contains Product (M:N)
  - Warehouse receives PurchaseOrder (1:N)
  - Warehouse hosts StockAudit (1:N)
  - StockAudit counts Product (M:N)

In PostgreSQL these become ten tables: `CATEGORY`, `PRODUCT`, `SUPPLIER`, `WAREHOUSE`, `PURCHASEORDER`, `STOCKAUDIT`, and the relationship tables `SUPPLIERPRODUCT`, `STORAGE`, `POCONTAINS` and `AUDITCOUNT`.

## Business rules

### Enforced by the database (`createTables.sql`)

- Every table has a primary key. Relationship tables use composite keys (`SUPPLIERPRODUCT (sid, pid)`, `STORAGE (pid, wid)`, `POCONTAINS (po_id, pid)`, `AUDITCOUNT (a_id, pid)`).
- Every product has exactly one category (`PRODUCT.cid` is `NOT NULL` and references `CATEGORY`).
- Every purchase order has exactly one supplier and one destination warehouse, and every audit belongs to one warehouse (`NOT NULL` foreign keys).
- Product SKUs are unique (`unique_sku`) and supplier emails are unique (`unique_supplier_email`).
- Unit cost, reorder threshold and quantity on hand cannot be negative (`negative_unit_cost`, `negative_reorder`, `negative_qty`).
- A record cannot be deleted while other records still reference it (foreign keys).

### Enforced by the application (`EmbeddedSQL.java`)

- Required text fields cannot be empty. Numbers must be whole numbers >= 0. Dates must be `YYYY-MM-DD`.
- Order status must be one of Pending, Ordered, Partially Received, Received or Cancelled.
- A new purchase order's expected date cannot be before its order date (checked when the order is created).
- A supplier email must contain `@`.
- A line item's quantity must be at least 1.
- A purchase order whose status is Received or Partially Received cannot be deleted.
- Deleting a purchase order removes its line items and the order in one transaction, which is rolled back on failure.
- A product needs reordering when its total stock across all warehouses is below its reorder threshold (used by the low-stock search and report 3).

## Assumptions

- Users keep proper count of the physical inventory and do any checks needed outside the database.
- The database is only responsible for reporting discrepancies between the data and what is in the warehouse.

## Files

| File | Purpose |
|---|---|
| `createTables.sql` | Drops and recreates all tables with keys and constraints |
| `loadData.sql` | Loads the CSV files from the `data/` folder |
| `data/*.csv` | Data for all 10 tables (about 50,000 rows in total) |
| `sampleData.sql` | Small hand-written data set (optional alternative to the CSV files) |
| `createPostgreDB.sh` | Creates the database `ProjectInv`, creates the tables and loads the CSV data (`--with-tests` also runs `invalidTests.sql`) |
| `invalidTests.sql` | 13 statements that are expected to fail, showing the integrity constraints working |
| `EmbeddedSQL.java` | The application |
| `compile.sh` | Compiles and runs the application |
| `pg73jdbc3.jar` | PostgreSQL JDBC driver |
| `queries.sql` | The six report queries |
| `create-indexes.sql` | Index definitions used in the performance analysis |
| `measure.sh` | Reloads the data, then times every query in `queries.sql` and runs `EXPLAIN ANALYZE` on Queries 1 and 2, without and then with the indexes |
| `startPostgreSQL.sh`, `stopPostgreDB.sh` | Start and stop the PostgreSQL server |

## Setup and run

Run everything from the project folder (the one that contains `data/`), on the CS 166 environment.

1. Start PostgreSQL:
   ```
   source startPostgreSQL.sh
   ```
2. Create the database `ProjectInv`, create the tables and load the data:
   ```
   source createPostgreDB.sh
   ```
   Add `--with-tests` to also run the invalid-data tests. Errors printed by those tests are expected. If the database already exists, `cs166_createdb` prints an error, which is fine.
3. Compile and run the application:
   ```
   source compile.sh
   ```
   This compiles `EmbeddedSQL.java` with `pg73jdbc3.jar` on the classpath and runs it as `java EmbeddedSQL ProjectInv $PGPORT $USER`.
4. When finished, choose `0` to exit, then stop the server:
   ```
   source stopPostgreDB.sh
   ```

`createPostgreDB.sh` can be re-run at any time. It drops and recreates the tables.

To load the small hand-written data set instead of the CSV files, uncomment the `sampleData.sql` lines in `createPostgreDB.sh` and comment out the `loadData.sql` lines.

## Using the application

The application is a numbered text menu. Type the number of an option and press Enter. Every submenu has `0` to go back, and `0` on the main menu exits.

**Main menu:** 1. Insert, 2. Search, 3. Update, 4. Delete, 5. Reports

### Insert

- **Product:** lists the categories, then asks for category id, SKU, name, brand, unit cost and reorder threshold.
- **Supplier:** asks for name, contact name, email and phone.
- **Purchase order:** lists suppliers and warehouses, then asks for supplier id, warehouse id, order date, expected date and status. The received date starts empty.
- **Add line items to Order:** asks for a purchase order id, lists the products that order's supplier sells, then asks for product id, quantity ordered and unit price. Quantity received starts at 0.

New ids are assigned automatically (largest existing id + 1).

### Search

- **Products:** keyword matched against name, SKU, brand and category, with an optional "low stock only" filter.
- **Suppliers of a product:** by product name or SKU, showing supplier, email, supplier price and lead time.
- **Purchase orders:** by status text and supplier name text, showing the order total.
- **Line items of an order:** by purchase order id.
- **Stock by warehouse:** by warehouse name text, showing aisle, shelf and quantity on hand per product.

### Update

Enter a record id, the current row is shown, then pick one field to change.

- **Product:** sku, name, brand, unit_cost, reorder_threshold, cid
- **Supplier:** name, contact_name, email, phone
- **Purchase order:** expected_date, received_date, status

### Delete

- **Product** and **Supplier:** deleted by id. If other records still reference them, the database error is shown and nothing is deleted.
- **Purchase order:** refused for Received and Partially Received orders. Otherwise the line items and the order are deleted together in one transaction.

### Reports

Runs the six queries in `queries.sql` (see below) and prints the results.

### Input handling and errors

All user input goes through `PreparedStatement` parameters. Table and column names in the update and delete code are fixed values chosen by the menu, not typed by the user. Invalid input is asked for again. Database errors (duplicates, missing references, referenced records) are printed as `Database error: ...` and the program keeps running. If the database connection cannot be made at startup, the program prints an error and exits.

## Reports (`queries.sql`)

| # | Kind | Question answered |
|---|---|---|
| 1 | Multi-table join | Which open (Pending/Ordered) purchase orders exist, with their supplier and warehouse? |
| 2 | Aggregate | How many products and how many total units does each warehouse store? |
| 3 | Subquery | Which products have total stock below their reorder threshold? (first 100 by id) |
| 4 | All related records (`NOT EXISTS`) | Which purchase orders have no line item received for less than the quantity ordered? |
| 5 | Ranking | Which 5 suppliers have the highest total value ordered? |
| 6 | Audit | Per warehouse, how many audit counts disagreed with the system quantity, and by how many units in total? |

They can also be run directly against the database:

```
cs166_psql ProjectInv < queries.sql
```

## Integrity tests

`invalidTests.sql` contains 13 statements that are expected to fail: negative cost, threshold and quantity (CHECK), duplicate product id and duplicate storage row (PRIMARY KEY), a product with a nonexistent category and an order with a nonexistent supplier (FOREIGN KEY), a supplier without an email (NOT NULL), deleting a referenced product and a referenced supplier (FOREIGN KEY on DELETE), a failed transaction that rolls back, a duplicate SKU and a duplicate supplier email (UNIQUE). Run them with:

```
source createPostgreDB.sh --with-tests
```

## Indexing and performance analysis

`create-indexes.sql` creates three indexes:

| Index | Column | Used for |
|---|---|---|
| `idx_po_status` | `PURCHASEORDER (status)` | Query 1 filters on status |
| `idx_storage_wid` | `STORAGE (wid)` | Query 2 groups by warehouse |
| `idx_po_sid` | `PURCHASEORDER (sid)` | Query 5 joins on supplier |

Start PostgreSQL, then run:

```
source measure.sh
```

`measure.sh` recreates the tables and reloads the data, runs `ANALYZE`, and then prints the time of each query in `queries.sql` without indexes. It prints the `EXPLAIN ANALYZE` plans for Queries 1 and 2, creates the indexes from `create-indexes.sql`, and prints the times and plans again.

Results (plans, times before and after, and trade-offs) are written up in the final report.