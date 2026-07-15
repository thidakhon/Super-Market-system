# Supermarket Billing System

Java Swing + JDBC + PostgreSQL desktop app, built from your Figma mockups and project proposal.

## Screens implemented
- **Welcome** – splash/login screen with Enter button
- **Dashboard** – total products / total stock / low-stock cards + product table
- **Products** – add / edit / delete / search products, optional image picker
- **Billing (POS)** – product grid, click **+** to add to the current bill, Delete/Clear/Print
- **History** – all past sold items with time (joined from bills + bill_items)
- **Receipt** – styled receipt for the last bill, with a real "Pay & Print" (opens your OS print dialog)

Extra feature from the proposal: **low-stock detection** — `Product.isLowStock()` and the
Dashboard's "Low Stock Items" card use `low_stock_limit` per product; `ProductDAO.getLowStockProducts()`
is ready to wire into a notification/badge if you want to surface it further.

## Requirements
- JDK 17+ (this environment only had a JRE, so the code hasn't been compiled here — install a full JDK locally)
- Maven 3.8+
- PostgreSQL 13+ running locally

## 1. Set up the database
```bash
psql -U postgres -f sql/schema.sql
```
This creates `supermarket_db`, the `products`, `bills`, `bill_items` tables, and seeds the sample
products from your Figma mock.

## 2. Configure the DB connection
Edit `src/main/java/com/supermarket/db/DatabaseConnection.java` (or set environment variables
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) to match your local Postgres credentials.

## 3. Run it
```bash
mvn compile exec:java
```
or build a runnable jar:
```bash
mvn clean package
java -jar target/supermarket-billing-system.jar
```

## Project layout
```
src/main/java/com/supermarket/
  Main.java                 entry point
  db/DatabaseConnection.java JDBC connection helper
  model/                    Product, Bill, BillItem, HistoryRecord
  dao/                      ProductDAO, BillDAO, HistoryDAO (all SQL lives here)
  ui/                       WelcomeFrame, MainFrame, Sidebar, and one panel per screen
  util/UIConstants.java     shared colors/fonts matching your Figma theme
sql/schema.sql              PostgreSQL schema + seed data
```

## How the flow connects (matches your proposal's modules)
1. **Products module** → `ProductsPanel` + `ProductDAO`: full CRUD, feeds the Dashboard table and the POS grid.
2. **Billing module** → `BillingPanel`: click a product card to add it to the cart (right-hand "Current Bill").
   Hitting **Print** calls `BillDAO.saveBill(...)`, which inserts the `bills` + `bill_items` rows and
   decrements `products.qty` inside a single DB transaction, then opens the Receipt screen.
3. **Sales History module** → `HistoryPanel` + `HistoryDAO`: reads `bill_items JOIN bills`, so every
   completed sale automatically shows up here — no separate logging needed.
4. **Receipt module** → `ReceiptPanel`: renders whatever `Bill` object it's handed and can send it to a
   real printer via `Pay & Print`.

## Notes / things you may want to extend for the assignment
- There's no real authentication yet — the Welcome screen's "Enter" just opens the main window. If your
  course requires login, add a `users` table + a simple `AuthDAO` and swap the Enter button's action.
- Search boxes currently filter by name/ID (the mock's "search by employee name" placeholder was adapted
  since there's no employee table in the proposal's scope — happy to add one if you want cashier accounts).
- Pagination controls shown in the Figma (page numbers 1–5) aren't wired up yet; tables currently show all
  rows. Let me know if you want real pagination added to the DAO queries (`LIMIT`/`OFFSET`).
