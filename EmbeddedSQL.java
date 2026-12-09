/*
 * Template JAVA User Interface
 * =============================
 *
 * Database Management Systems
 * Department of Computer Science &amp; Engineering
 * University of California - Riverside
 *
 * Target DBMS: 'Postgres'
 *
 */


import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Types;
import java.sql.Date;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

/**
 * This class defines a simple embedded SQL utility class that is designed to
 * work with PostgreSQL JDBC drivers.
 *
 */
public class EmbeddedSQL {

   // reference to physical database connection.
   private Connection _connection = null;

   // handling the keyboard inputs through a BufferedReader
   // This variable can be global for convenience.
   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));

   /**
    * Creates a new instance of EmbeddedSQL
    *
    * @param hostname the MySQL or PostgreSQL server hostname
    * @param database the name of the database
    * @param username the user name used to login to the database
    * @param password the user login password
    * @throws java.sql.SQLException when failed to make a connection.
    */
   public EmbeddedSQL (String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         // constructs the connection URL
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");

         // obtain a physical connection
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }//end catch
   }//end EmbeddedSQL

   /**
    * Method to execute an update SQL statement.  Update SQL instructions
    * includes CREATE, INSERT, UPDATE, DELETE, and DROP.
    *
    * @param sql the input SQL string
    * @throws java.sql.SQLException when update failed
    */
   public void executeUpdate (String sql) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the update instruction
      stmt.executeUpdate (sql);

      // close the instruction
      stmt.close ();
   }//end executeUpdate

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and outputs the results to
    * standard out.
    *
    * @param query the input query string
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */

   //                   NO LONGER USED
   // public int executeQuery (String query) throws SQLException {
   //    // creates a statement object
   //    Statement stmt = this._connection.createStatement ();

   //    // issues the query instruction
   //    ResultSet rs = stmt.executeQuery (query);

   //    /*
   //     ** obtains the metadata object for the returned result set.  The metadata
   //     ** contains row and column info.
   //     */
   //    ResultSetMetaData rsmd = rs.getMetaData ();
   //    int numCol = rsmd.getColumnCount ();
   //    int rowCount = 0;

   //    // iterates through the result set and output them to standard out.
   //    boolean outputHeader = true;
   //    while (rs.next()){
	//  if(outputHeader){
	//     for(int i = 1; i <= numCol; i++){
	// 	System.out.print(rsmd.getColumnName(i) + "\t");
	//     }
	//     System.out.println();
	//     outputHeader = false;
	//  }
   //       for (int i=1; i<=numCol; ++i)
   //          System.out.print (rs.getString (i) + "\t");
   //       System.out.println ();
   //       ++rowCount;
   //    }//end while
   //    stmt.close ();
   //    return rowCount;
   // }//end executeQuery

   /**
    * Method to close the physical connection if it is open.
    */
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }//end if
      }catch (SQLException e){
         // ignored.
      }//end try
   }//end cleanup

   /**
    * The main execution method
    *
    * @param args the command line arguments this inclues the <mysql|pgsql> <login file>
    */
   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            EmbeddedSQL.class.getName () +
            " <dbname> <port> <user>");
         return;
      }//end if
      
      Greeting();
      EmbeddedSQL esql = null;
      try{
         // use postgres JDBC driver.
         Class.forName ("org.postgresql.Driver").newInstance ();
         // instantiate the EmbeddedSQL object and creates a physical
         // connection.
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new EmbeddedSQL (dbname, dbport, user, "");

         // Main Menu
         boolean keepon = true;
         while(keepon) {
            System.out.println("\n\nMAIN MENU");
            System.out.println("---------");
            System.out.println("1. Insert");
            System.out.println("2. Search");
            System.out.println("3. Update");
            System.out.println("4. Delete");
            System.out.println("5. Reports");
            System.out.println("0. < EXIT");

            try {
               switch (readChoice()){
                  case 1: insertMenu(esql); break;
                  case 2: searchMenu(esql); break;
                  case 3: updateMenu(esql); break;
                  case 4: deleteMenu(esql); break;
                  case 5: reportsMenu(esql); break;
                  case 0: keepon = false; break;
                  default : System.out.println("Unrecognized choice!"); break;
               }//end switch
            }catch(SQLException e){
               System.out.println("Database error: " + e.getMessage());
            }
         }//end while

      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         // make sure to cleanup the created table and close the connection.
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }//end if
         }catch (Exception e) {
            // ignored.
         }//end try
      }//end try
   }//end main

   // Insert Menu
   static void insertMenu(EmbeddedSQL esql) throws Exception {
      System.out.println("\n\nINSERT");
      System.out.println("------");
      System.out.println("1. Product");
      System.out.println("2. Supplier");
      System.out.println("3. Purchase order");
      System.out.println("4. Add line items to Order");
      System.out.println("0. < Back");

      switch (readChoice()) {
         case 1: insertProduct(esql); break;
         case 2: insertSupplier(esql); break;
         case 3: insertPO(esql); break;
         case 4: insertItem(esql); break;
         case 0: break;
         default: System.out.println("Unrecognized choice!"); break;
      }
   }

   // Search Menu
   static void searchMenu(EmbeddedSQL esql) throws Exception {
      System.out.println("\n\nSEARCH");
      System.out.println("------");
      System.out.println("1. Products (keyword / low stock)");
      System.out.println("2. Suppliers of a product");
      System.out.println("3. Purchase orders");
      System.out.println("4. Line items of an order");
      System.out.println("5. Stock by warehouse");
      System.out.println("0. < Back");

      switch (readChoice()) {
         case 1: searchProducts(esql); break;
         case 2: searchSuppliers(esql); break;
         case 3: searchPOs(esql); break;
         case 4: searchLines(esql); break;
         case 5: searchStock(esql); break;
         case 0: break;
         default: System.out.println("Unrecognized choice!"); break;
      }
   }

   // Update Menu
   static void updateMenu(EmbeddedSQL esql) throws Exception {
      System.out.println("\n\nUPDATE");
      System.out.println("------");
      System.out.println("1. Product");
      System.out.println("2. Supplier");
      System.out.println("3. Purchase order");
      System.out.println("0. < Back");

      switch (readChoice()) {
         case 1: updateField(esql, "PRODUCT",
                     new String[] {"sku", "name", "brand", "unit_cost", "reorder_threshold", "cid"},
                     new char[] {'s', 's', 's', 'i', 'i', 'i'}); break;
         case 2: updateField(esql, "SUPPLIER",
                     new String[] {"name", "contact_name", "email", "phone"},
                     new char[] {'s', 's', 's', 's'}); break;
         case 3: updateField(esql, "PURCHASEORDER",
                     new String[] {"expected_date", "received_date", "status"},
                     new char[] {'d', 'd', 't'}); break;
         case 0: break;
         default: System.out.println("Unrecognized choice!"); break;
      }
   }

   // Delete Menu
   static void deleteMenu(EmbeddedSQL esql) throws Exception {
      System.out.println("\n\nDELETE");
      System.out.println("------");
      System.out.println("1. Product");
      System.out.println("2. Supplier");
      System.out.println("3. Purchase order");
      System.out.println("0. < Back");

      switch (readChoice()) {
         case 1: deleteById(esql, "PRODUCT"); break;
         case 2: deleteById(esql, "SUPPLIER"); break;
         case 3: deletePO(esql); break;
         case 0: break;
         default: System.out.println("Unrecognized choice!"); break;
      }
   }

   // SQL Reports Menu
   static void reportsMenu(EmbeddedSQL esql) throws Exception {
      System.out.println("\n\nREPORTS");
      System.out.println("-------");
      System.out.println("1. Open purchase orders");
      System.out.println("2. Stock totals by warehouse");
      System.out.println("3. Products below reorder threshold");
      System.out.println("4. Orders received in full");
      System.out.println("5. Top 5 suppliers by spend");
      System.out.println("6. Audit mismatches by warehouse");
      System.out.println("0. < Back");

      switch (readChoice()) {
         case 1: reportOpenOrders(esql); break;
         case 2: reportWarehouseStock(esql); break;
         case 3: reportLowStock(esql); break;
         case 4: reportReceivedInFull(esql); break;
         case 5: reportTopSuppliers(esql); break;
         case 6: reportAuditMismatches(esql); break;
         case 0: break;
         default: System.out.println("Unrecognized choice!"); break;
      }
   }

   
   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "              User Interface      	               \n" +
         "*******************************************************\n");
   }//end Greeting

   /*
    * Reads the users choice given from the keyboard
    * @int
    **/
   public static int readChoice() {
      int input;
      // returns only if a correct value is given.
      do {
         System.out.print("Please make your choice: ");
         try { // read the integer, parse it and break.
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
            continue;
         }//end try
      }while (true);
      return input;
   }//end readChoice

   // Helpers and menu actions

   static final String[] STATUS = {"Pending", "Ordered", "Partially Received", "Received", "Cancelled"};

   // Runs INSERT / UPDATE / DELETE. Returns how many rows were changed.
   public int update(PreparedStatement stmt) throws SQLException {
      int rowsChanged = stmt.executeUpdate();
      stmt.close();
      return rowsChanged;
   }

   // Runs a SELECT and prints the results. Returns how many rows were found.
   public int query(PreparedStatement stmt) throws SQLException {
   ResultSet rs = stmt.executeQuery();

   ResultSetMetaData meta = rs.getMetaData();
   int numCols = meta.getColumnCount();

   // Print the column names
   for (int i = 1; i <= numCols; i++) {
      String text = meta.getColumnName(i);
      while (text.length() < 25) { // adds space between column names
         text = text + " ";
      }
      System.out.print(text);
   }
   System.out.println();

   // Print a line of dashes under the header
   for (int i = 1; i <= numCols * 25; i++) {
      System.out.print("-");
   }
   System.out.println();

   // Print each row
   int rowCount = 0;
   while (rs.next()) {
      for (int i = 1; i <= numCols; i++) {
         String text = rs.getString(i);
         if (text == null) {
            text = "NULL";
         }
         while (text.length() < 25) { // adds space between entries
            text = text + " ";
         }
         System.out.print(text);
      }
      System.out.println();
      rowCount++;
   }
   System.out.println("(" + rowCount + " row(s))");

   stmt.close();
   return rowCount;
}

   // Runs a SELECT and returns the first column of the first row (null if no rows).
   public String one(PreparedStatement stmt) throws SQLException {
      ResultSet rs = stmt.executeQuery();
      String result = null;
      if (rs.next()) {
         result = rs.getString(1);
      }
      stmt.close();
      return result;
   }

   // New entries get their id = largest id + 1.
   public int nextId(String table) throws SQLException {
      String next = one(_connection.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM " + table));
      return Integer.parseInt(next);
   }

   // Shows a prompt, then reads one line. Keeps asking until it's not empty.
   static String userIn(String label) throws IOException {
      while (true) {
         System.out.println("\t" + label);   // println puts the answer on the next line
         System.out.print("\t> ");
         String line = in.readLine();
         if (line == null) {
            throw new IOException("Input closed");
         }
         line = line.trim();
         if (line.length() > 0) {
            return line;
         }
         System.out.println("\tThis field is required.");
      }
   }

   // Reads a whole number that is 0 or more.
   static int userInInt(String label) throws IOException {
      while (true) {
         String text = userIn(label);
         try {
            int number = Integer.parseInt(text);
            if (number >= 0) {
               return number;
            }
         } catch (NumberFormatException ex) {
            // not a number, so we fall through to the message below
         }
         System.out.println("\tEnter a whole number >= 0.");
      }
   }

   // Reads a date typed as YYYY-MM-DD.
   static Date userInDate(String label) throws IOException {
      while (true) {
         String text = userIn(label + " (YYYY-MM-DD)");
         try {
            java.time.LocalDate parsed = java.time.LocalDate.parse(text);
            return Date.valueOf(parsed);
         } catch (java.time.format.DateTimeParseException ex) {
            System.out.println("\tUse the format YYYY-MM-DD.");
         }
      }
   }

   // Reads a status and checks it against the STATUS list.
   static String userInStatus() throws IOException {
      while (true) {
         String text = userIn("Status (Pending / Ordered / Partially Received / Received / Cancelled)");
         for (int i = 0; i < STATUS.length; i++) {
            if (STATUS[i].equalsIgnoreCase(text)) {
               return STATUS[i];
            }
         }
         System.out.println("\tInvalid status.");
      }
   }

   // ================================================================
   // 1. INSERT
   // ================================================================

   static void insertProduct(EmbeddedSQL esql) throws Exception {
      PreparedStatement categories = esql._connection.prepareStatement("SELECT id, name FROM CATEGORY ORDER BY id");
      esql.query(categories);

      int categoryId = userInInt("Category id");
      String sku = userIn("SKU");
      String name = userIn("Product name");
      String brand = userIn("Brand");
      int cost = userInInt("Unit cost");
      int reorder = userInInt("Reorder threshold");

      int id = esql.nextId("PRODUCT");
      // Each ? is filled in below. The first ? is number 1.
      PreparedStatement stmt = esql._connection.prepareStatement(
      "INSERT INTO PRODUCT (id, sku, name, brand, unit_cost, reorder_threshold, cid) "
      + "VALUES (?, ?, ?, ?, ?, ?, ?)");
      stmt.setInt(1, id);
      stmt.setString(2, sku);
      stmt.setString(3, name);
      stmt.setString(4, brand);
      stmt.setInt(5, cost);
      stmt.setInt(6, reorder);
      stmt.setInt(7, categoryId);
      esql.update(stmt);

      System.out.println("Product created with id " + id);
   }

   static void insertSupplier(EmbeddedSQL esql) throws Exception {
      String name = userIn("Supplier name");
      String contact = userIn("Contact name");
      String email = userIn("Email");
      String phone = userIn("Phone");

      if (!email.contains("@")) {
         System.out.println("Invalid email. Nothing inserted.");
         return;
      }

      int id = esql.nextId("SUPPLIER");
      PreparedStatement stmt = esql._connection.prepareStatement(
            "INSERT INTO SUPPLIER (id, name, contact_name, email, phone) VALUES (?, ?, ?, ?, ?)");
      stmt.setInt(1, id);
      stmt.setString(2, name);
      stmt.setString(3, contact);
      stmt.setString(4, email);
      stmt.setString(5, phone);
      esql.update(stmt);

      System.out.println("Supplier created with id " + id);
   }

   static void insertPO(EmbeddedSQL esql) throws Exception {
      PreparedStatement suppliers = esql._connection.prepareStatement("SELECT id, name FROM SUPPLIER ORDER BY id");
      esql.query(suppliers);
      int supplierId = userInInt("Supplier id");

      PreparedStatement warehouses = esql._connection.prepareStatement("SELECT id, name, city FROM WAREHOUSE ORDER BY id");
      esql.query(warehouses);
      int warehouseId = userInInt("Warehouse id");

      Date orderDate = userInDate("Order date");
      Date expectedDate = userInDate("Expected date");
      if (expectedDate.before(orderDate)) {
         System.out.println("Expected date cannot be before the order date.");
         return;
      }

      String status = userInStatus();

      int id = esql.nextId("PURCHASEORDER");
      PreparedStatement stmt = esql._connection.prepareStatement(
            "INSERT INTO PURCHASEORDER (id, order_date, expected_date, received_date, status, sid, wid) "
            + "VALUES (?, ?, ?, NULL, ?, ?, ?)");
      stmt.setInt(1, id);
      stmt.setDate(2, orderDate);
      stmt.setDate(3, expectedDate);
      stmt.setString(4, status);
      stmt.setInt(5, supplierId);
      stmt.setInt(6, warehouseId);
      esql.update(stmt);

      System.out.println("Purchase order created with id " + id);
   }

   static void insertItem(EmbeddedSQL esql) throws Exception {
      int poId = userInInt("Purchase order id");

      PreparedStatement find = esql._connection.prepareStatement("SELECT 1 FROM PURCHASEORDER WHERE id = ?");
      find.setInt(1, poId);
      if (esql.one(find) == null) {
         System.out.println("No such order.");
         return;
      }

      // Show the products this order's supplier sells
      PreparedStatement products = esql._connection.prepareStatement(
            "SELECT pid, supplier_price FROM SUPPLIERPRODUCT "
            + "WHERE sid = (SELECT sid FROM PURCHASEORDER WHERE id = ?)");
      products.setInt(1, poId);
      esql.query(products);

      int productId = userInInt("Product id");
      int quantity = userInInt("Quantity ordered");
      int price = userInInt("Unit price");
      if (quantity == 0) {
         System.out.println("Quantity must be at least 1.");
         return;
      }

      PreparedStatement stmt = esql._connection.prepareStatement(
            "INSERT INTO POCONTAINS (po_id, pid, qty_ordered, qty_received, unit_price) "
            + "VALUES (?, ?, ?, 0, ?)");
      stmt.setInt(1, poId);
      stmt.setInt(2, productId);
      stmt.setInt(3, quantity);
      stmt.setInt(4, price);
      esql.update(stmt);

      System.out.println("Line item added.");
   }

   // ================================================================
   // 2. SEARCH
   // ================================================================

   static void searchProducts(EmbeddedSQL esql) throws Exception {
      String word = userIn("Keyword in name, SKU, brand or category");
      String answer = userIn("Only low-stock products? (y/n)");
      String pattern = "%" + word + "%";   // the % signs mean "contains"

      String sql = "SELECT p.id, p.sku, p.name, c.name AS category, p.unit_cost, "
                 + "COALESCE(SUM(s.qty_on_hand), 0) AS in_stock, p.reorder_threshold "
                 + "FROM PRODUCT p "
                 + "JOIN CATEGORY c ON p.cid = c.id "
                 + "LEFT JOIN STORAGE s ON s.pid = p.id "
                 + "WHERE p.name ILIKE ? "
                 + "OR p.sku ILIKE ? "
                 + "OR p.brand ILIKE ? "
                 + "OR c.name ILIKE ? "
                 + "GROUP BY p.id, p.sku, p.name, p.unit_cost, p.reorder_threshold, c.name ";

      // adds the low-stock filter
      if (answer.equalsIgnoreCase("y")) {
         sql = sql + "HAVING COALESCE(SUM(s.qty_on_hand), 0) < p.reorder_threshold ";
      }
      sql = sql + "ORDER BY p.id";

      PreparedStatement stmt = esql._connection.prepareStatement(sql);
      stmt.setString(1, pattern);
      stmt.setString(2, pattern);
      stmt.setString(3, pattern);
      stmt.setString(4, pattern);
      esql.query(stmt);
   }

   static void searchSuppliers(EmbeddedSQL esql) throws Exception {
      String word = userIn("Product name or SKU");
      String pattern = "%" + word + "%";

      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT p.name AS product, s.name AS supplier, s.email, sp.supplier_price, sp.lead_time_days "
               + "FROM SUPPLIERPRODUCT sp "
               + "JOIN SUPPLIER s ON sp.sid = s.id "
               + "JOIN PRODUCT p ON sp.pid = p.id "
               + "WHERE p.name ILIKE ? OR p.sku ILIKE ? "
               + "ORDER BY p.name, sp.supplier_price");
      stmt.setString(1, pattern);
      stmt.setString(2, pattern);
      esql.query(stmt);
   }

   static void searchPOs(EmbeddedSQL esql) throws Exception {
      String status = userIn("Status contains");
      String supplier = userIn("Supplier name contains");

      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT po.id, po.order_date, po.expected_date, po.status, "
               + "s.name AS supplier, w.name AS warehouse, "
               + "COALESCE(SUM(pc.qty_ordered * pc.unit_price), 0) AS total "
               + "FROM PURCHASEORDER po "
               + "JOIN SUPPLIER s ON po.sid = s.id "
               + "JOIN WAREHOUSE w ON po.wid = w.id "
               + "LEFT JOIN POCONTAINS pc ON pc.po_id = po.id "
               + "WHERE po.status ILIKE ? AND s.name ILIKE ? "
               + "GROUP BY po.id, po.order_date, po.expected_date, po.status, s.name, w.name "
               + "ORDER BY po.id");
      stmt.setString(1, "%" + status + "%");
      stmt.setString(2, "%" + supplier + "%");
      esql.query(stmt);
   }

   static void searchLines(EmbeddedSQL esql) throws Exception {
      int poId = userInInt("Purchase order id");

      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT p.sku, p.name, pc.qty_ordered, pc.qty_received, pc.unit_price "
               + "FROM POCONTAINS pc "
               + "JOIN PRODUCT p ON pc.pid = p.id "
               + "WHERE pc.po_id = ? "
               + "ORDER BY p.id");
      stmt.setInt(1, poId);
      esql.query(stmt);
   }

   static void searchStock(EmbeddedSQL esql) throws Exception {
      String warehouse = userIn("Warehouse name contains");

      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT w.name AS warehouse, p.name AS product, s.aisle, s.shelf, s.qty_on_hand "
               + "FROM STORAGE s "
               + "JOIN WAREHOUSE w ON s.wid = w.id "
               + "JOIN PRODUCT p ON s.pid = p.id "
               + "WHERE w.name ILIKE ? "
               + "ORDER BY w.id, p.id");
      stmt.setString(1, "%" + warehouse + "%");
      esql.query(stmt);
   }

   // ================================================================
   // 3. UPDATE
   // ================================================================

   //   's' = text, 'i' = number, 'd' = date, 't' = status
   static void updateField(EmbeddedSQL esql, String table, String[] cols, char[] types) throws Exception {
      int id = userInInt("Id of the record to update");

      PreparedStatement check = esql._connection.prepareStatement("SELECT 1 FROM " + table + " WHERE id = ?");
      check.setInt(1, id);
      if (esql.one(check) == null) {
         System.out.println("No record with that id.");
         return;
      }

      // Show the current record and the list of columns
      PreparedStatement show = esql._connection.prepareStatement("SELECT * FROM " + table + " WHERE id = ?");
      show.setInt(1, id);
      esql.query(show);
      for (int i = 0; i < cols.length; i++) {
         System.out.println("\t" + (i + 1) + ". " + cols[i]);
      }

      int choice = userInInt("Field number to change") - 1;
      if (choice < 0 || choice >= cols.length) {
         System.out.println("Invalid field number.");
         return;
      }

      // table and cols[] are fixed names written in this program (not user input), so
      // they can be part of the sql. Only the new value and the id are filled in with ?.
      PreparedStatement stmt = esql._connection.prepareStatement(
            "UPDATE " + table + " SET " + cols[choice] + " = ? WHERE id = ?");
      if (types[choice] == 'i') {
         stmt.setInt(1, userInInt("New value"));
      } else if (types[choice] == 'd') {
         stmt.setDate(1, userInDate("New date"));
      } else if (types[choice] == 't') {
         stmt.setString(1, userInStatus());
      } else {
         stmt.setString(1, userIn("New value"));
      }
      stmt.setInt(2, id);
      esql.update(stmt);
      System.out.println("Record updated.");
   }

   // ================================================================
   // 4. DELETE
   // ================================================================

   static void deleteById(EmbeddedSQL esql, String table) throws Exception {
      int id = userInInt("Id of the record to delete");

      PreparedStatement stmt = esql._connection.prepareStatement("DELETE FROM " + table + " WHERE id = ?");
      stmt.setInt(1, id);
      int rowsDeleted = esql.update(stmt);
      if (rowsDeleted == 0) {
         System.out.println("No record with that id.");
      } else {
         System.out.println("Record deleted.");
      }
   }

   // Line items must be deleted before the order. Auto-commit is turned off so
   // both deletes succeed together, or neither happens.
   static void deletePO(EmbeddedSQL esql) throws Exception {
      int id = userInInt("Purchase order id to delete");

      PreparedStatement find = esql._connection.prepareStatement("SELECT status FROM PURCHASEORDER WHERE id = ?");
      find.setInt(1, id);
      String status = esql.one(find);
      if (status == null) {
         System.out.println("No order with that id.");
         return;
      }
      if (status.equals("Received") || status.equals("Partially Received")) {
         System.out.println("Cannot delete: this order has already been received (status: " + status + ").");
         return;
      }

      esql._connection.setAutoCommit(false);
      try {
         PreparedStatement deleteLines = esql._connection.prepareStatement("DELETE FROM POCONTAINS WHERE po_id = ?");
         deleteLines.setInt(1, id);
         esql.update(deleteLines);

         PreparedStatement deleteOrder = esql._connection.prepareStatement("DELETE FROM PURCHASEORDER WHERE id = ?");
         deleteOrder.setInt(1, id);
         esql.update(deleteOrder);
         esql._connection.commit();
         System.out.println("Order and its line items deleted.");
      } catch (SQLException ex) {
         esql._connection.rollback();
         throw ex;
      } finally {
         esql._connection.setAutoCommit(true);
      }
   }

   // ================================================================
   // 4. SQL REPORTS
   // ================================================================

   // (join) open purchase orders with their supplier and warehouse
   static void reportOpenOrders(EmbeddedSQL esql) throws Exception {
      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT po.id, po.order_date, po.status, s.name AS supplier, w.name AS warehouse "
               + "FROM PURCHASEORDER po "
               + "JOIN SUPPLIER s ON s.id = po.sid "
               + "JOIN WAREHOUSE w ON w.id = po.wid "
               + "WHERE po.status IN ('Pending', 'Ordered') "
               + "ORDER BY po.order_date");
      esql.query(stmt);
   }

   // (aggregate) number of products and total units stored in each warehouse
   static void reportWarehouseStock(EmbeddedSQL esql) throws Exception {
      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT w.name AS warehouse, COUNT(*) AS products_stored, SUM(s.qty_on_hand) AS total_units "
               + "FROM WAREHOUSE w "
               + "JOIN STORAGE s ON s.wid = w.id "
               + "GROUP BY w.id, w.name");
      esql.query(stmt);
   }

   // (subquery) products whose total stock is below their reorder threshold
   static void reportLowStock(EmbeddedSQL esql) throws Exception {
      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT id, sku, name, reorder_threshold "
               + "FROM PRODUCT "
               + "WHERE reorder_threshold > (SELECT SUM(qty_on_hand) FROM STORAGE WHERE STORAGE.pid = PRODUCT.id) "
               + "ORDER BY id "
               + "LIMIT 100");
      esql.query(stmt);
   }

   // (all related records) purchase orders where every line item was received in full
   static void reportReceivedInFull(EmbeddedSQL esql) throws Exception {
      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT id, order_date, status "
               + "FROM PURCHASEORDER po "
               + "WHERE NOT EXISTS (SELECT 1 FROM POCONTAINS WHERE po_id = po.id AND qty_received < qty_ordered) "
               + "ORDER BY id");
      esql.query(stmt);
   }

   // (ranking) top 5 suppliers by total value ordered
   static void reportTopSuppliers(EmbeddedSQL esql) throws Exception {
      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT s.name AS supplier, SUM(pc.qty_ordered * pc.unit_price) AS total_spend "
               + "FROM SUPPLIER s "
               + "JOIN PURCHASEORDER po ON po.sid = s.id "
               + "JOIN POCONTAINS pc ON pc.po_id = po.id "
               + "GROUP BY s.id, s.name "
               + "ORDER BY total_spend DESC "
               + "LIMIT 5");
      esql.query(stmt);
   }

   // (audit) per warehouse: audit counts that mismatch with the system quantity, and the difference in stock
   static void reportAuditMismatches(EmbeddedSQL esql) throws Exception {
      PreparedStatement stmt = esql._connection.prepareStatement(
                 "SELECT w.name AS warehouse, COUNT(*) AS total_mismatch, SUM(ac.counted_qty - ac.system_qty) AS difference_in_stock "
               + "FROM STOCKAUDIT sa "
               + "JOIN WAREHOUSE w ON w.id = sa.wid "
               + "JOIN AUDITCOUNT ac ON ac.a_id = sa.id "
               + "WHERE NOT (ac.counted_qty = ac.system_qty) "
               + "GROUP BY w.id, w.name "
               + "ORDER BY total_mismatch DESC");
      esql.query(stmt);
   }

}//end EmbeddedSQL