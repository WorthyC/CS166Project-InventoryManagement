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

## Business rules enforced

- Every product has exactly one category.
- Every purchase order has exactly one supplier and one destination warehouse; every audit belongs to one warehouse.
- Product SKUs and supplier emails are unique.
- Unit cost, reorder threshold and quantity on hand cannot be negative.
- Order status is one of Pending, Ordered, Partially Received, Received or Cancelled, and the expected date cannot be before the order date.
- A purchase order that has been received cannot be deleted.
- A product needs reordering when its total stock across warehouses is below its reorder threshold.

## Assumptions

- Users keep proper count of the physical inventory and do any checks needed outside the database.
- The database is only responsible for reporting discrepancies between the data and what is in the warehouse.

## Files

| File | Purpose |
|---|---|
| `createTables.sql` | Drops and recreates all tables with keys and constraints |
| `loadData.sql` | Loads the CSV files from the `data/` folder |
| `data/*.csv` | Data for all 10 tables |
| `sampleData.sql` | Small hand-written data set (optional alternative to the CSV files) |
| `createPostgreDB.sh` | Creates the database and tables and loads the data (`--with-tests` also runs `invalidTests.sql`) |
| `invalidTests.sql` | 13 tests that are expected to fail, showing the integrity constraints working |
| `EmbeddedSQL.java` | The application |
| `compile.sh` | Compiles and runs the application |
| `queries.sql` | The six report queries (see below) |
| `create-indexes.sql` | Index definitions used in the performance analysis |
| `measure.sh` | Runs every query in `queries.sql` with `EXPLAIN ANALYZE` without and then with the indexes and prints the plans and times |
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
   Add `--with-tests` to also run the invalid-data tests. Errors printed by those tests are expected.

3. Compile and run the application:
   ```
   source compile.sh
   ```
4. When finished, choose `0` to exit, then stop the server:
   ```
   source stopPostgreDB.sh
   ```

`createPostgreDB.sh` can be re-run at any time. It drops and recreates the tables.

## Using the application

The application is a numbered text menu. Type the number of an option and press Enter.

- **Insert:** product, supplier, purchase order
- **Search:** products (keyword or low stock), suppliers of a product, purchase orders, line items of an order, stock by warehouse
- **Update:** product, supplier, purchase order
- **Delete:** product, supplier, purchase order

Menus list the available categories, suppliers and warehouses before asking for an id. Required fields, whole numbers, dates (`YYYY-MM-DD`) and order statuses are checked, and invalid input is asked for again.

All user input goes through `PreparedStatement`. Database errors (duplicates, missing references, referenced records) are reported without crashing the program. Deleting a purchase order removes its line items in a single transaction and is refused once the order has been received.

## Reports (`queries.sql`)

| # | Kind | Question answered |
|---|---|---|
| 1 | Multi-table join | Which open (Pending/Ordered) purchase orders exist, with their supplier and warehouse? |
| 2 | Aggregate | How many products and how many total units does each warehouse store? |
| 3 | Subquery | Which products have total stock below their reorder threshold? |
| 4 | All related records (`NOT EXISTS`) | Which purchase orders had every line item received in full? |
| 5 | Ranking | Which 5 suppliers have the highest total value ordered? |
| 6 | Audit | Per warehouse, how many audit counts disagreed with the system quantity, and by how many units in total? |

Run them against the database with:

```
cs166_psql ProjectInv < queries.sql
```

## Indexing and performance analysis

Start PostgreSQL, then run:

```
source measure.sh
```

`measure.sh` reloads the tables and data, runs each query in `queries.sql` with `EXPLAIN ANALYZE` without indexes, creates the indexes from `create-indexes.sql`, and runs the queries again. The execution plans and the execution time of each query, before and after indexing, are printed to the terminal.

Results (indexes created, plans, times before and after, and trade-offs) are written up in the final report.