# TODO - Fix: Add product + History behavior

## Step 1: Inspect current DAO/UI behavior
- [x] Read `ProductDAO.java`, `HistoryDAO.java`, `ProductsPanel.java`, `MainFrame.java`, and `schema.sql`.

## Step 2: Fix “can’t add new product”
- [x] Update `ProductDAO.addProduct()` to upsert on duplicate `product_id`.

## Step 3: Fix “old product still in history” (Option 3)
- [x] Implement history filtering so deleted/inactive products no longer show.
  - Update `HistoryDAO` queries to `JOIN products p` and add `WHERE p.is_active = TRUE`.

## Step 4: Build + sanity test
- [ ] `mvn test` / `mvn -q test` (or run app)
- [ ] Add a new product with a new ID -> verify it appears.
- [ ] Delete a product -> verify its prior entries are not shown in History.


