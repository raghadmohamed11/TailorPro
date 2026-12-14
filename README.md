# TailorPro

**TailorPro** is a Java object-oriented management application for tailoring shops, built with Apache NetBeans and Maven. It models customers and body measurements, tailors and active workload tracking, polymorphic garment items with dynamic pricing and estimated completion days, strategy-based order pricing, custom validation exceptions, SQL Server persistence (`TailorProDB`), a JavaFX view (`TailorProFX`), and JUnit 5 unit tests.

## Project Architecture & Packages

- `com.mycompany.tailorpro` — Application entry points (`TailorPro` for the console scenario and `TailorProFX` for the JavaFX orders view).
- `model` — Domain classes:
  - `Person` (base class) extended by `Customer` (with `Measurements`) and `Tailor` (with specialty and active order count).
  - `GarmentItem` (abstract base class) extended by `SuitItem`, `AlterationItem`, `DressItem`, and `EveningDress` (extending `DressItem`).
  - `Order` — Manages customer, measurements, assigned tailor, garment items, status (`Pending`, `In Progress`, `Delivered`), urgency flag, and pricing calculation.
- `strategy` — Strategy design pattern for total order pricing:
  - `PricingStrategy` interface implemented by `StandardPricing` (1.0x subtotal) and `UrgentPricing` (1.25x subtotal).
- `manager` — `OrderManager` for adding orders, looking up by ID, updating status, querying by status or urgency, listing orders, and calculating total revenue.
- `exception` — `InvalidOrderDataException` custom checked exception for invalid or missing data, duplicate order IDs, and null references.
- `persistence` — `OrderDatabaseStorage` for saving and loading orders, customers, measurements, tailors, and garment items (`OrderItems`) in `TailorProDB` (SQL Server) via JDBC transactions.

## Requirements & Setup

- **Java:** JDK 27 (`<maven.compiler.release>27</maven.compiler.release>`)
- **Build Tool:** Apache Maven
- **IDE:** Apache NetBeans (or any Maven-compatible IDE / CLI)
- **Database:** Microsoft SQL Server (`TailorProDB`) with `mssql-jdbc`
- **UI & Test Frameworks:** JavaFX (`TailorProFX`) and JUnit Jupiter (`5.10.2`)

## Build, Run, and Test

### In Apache NetBeans
1. Ensure SQL Server is running and the `TailorProDB` database and tables (`Customers`, `Measurements`, `Tailors`, `Orders`, `OrderItems`) are set up.
2. Open the **TailorPro** Maven project.
3. Right-click the project and select **Clean and Build** (or **Build**).
4. Run `TailorPro.java` (**Run File**) to execute the full console scenario and persist/load orders from `TailorProDB`, or run `TailorProFX.java` to launch the JavaFX view.
5. Run `OrderSystemTest.java` (**Test File** or project **Test**) to execute the JUnit 5 test suite.

### Via Command Line (Maven)

```bash
mvn clean test-compile
mvn exec:java
mvn test
```

## Sample Data & Verification Flow

### 1. Tailors & Customers
- **Tailors:**
  - `Raghad` (ID: `1`, Phone: `01001122334`, Specialty: `Dresses & Evening Wear`, Initial Active Orders: `0`)
  - `Sara` (ID: `2`, Phone: `01005566778`, Specialty: `Suits & Alterations`, Initial Active Orders: `0`)
- **Customers & Measurements (`chest, waist, hip, sleeve, length`):**
  - `Nada` (ID: `1`, Phone: `01112233445`) — `Measurements(90, 72, 96, 60, 140)`
  - `Doha` (ID: `2`, Phone: `01223344556`) — `Measurements(86, 68, 94, 58, 135)`
  - `Mariam` (ID: `3`, Phone: `01098765432`) — `Measurements(94, 76, 100, 62, 145)`
  - `Salma` (ID: `4`, Phone: `01554433221`) — `Measurements(88, 70, 95, 59, 138)`

### 2. Sample Orders & Pricing Breakdown
- **ORD1** (`Nada` | Normal | Status: `Pending` | Assigned to `Raghad`):
  - `DressItem(specialDesign=true, id="ITM-101", basePrice=400, fabricFromShop=true)` -> `900.0` (8 days)
  - **Subtotal:** `900.0` | **Total (`StandardPricing`):** `900.0` | **Estimated Days:** `8`
- **ORD2** (`Doha` | Urgent | Status: `Delivered` | Assigned to `Raghad`):
  - `EveningDress(lined=true, specialDesign=true, id="ITM-102", basePrice=800, fabricFromShop=true)` -> `1400.0` (9 days)
  - `DressItem(specialDesign=false, id="ITM-103", basePrice=350, fabricFromShop=false)` -> `350.0` (6 days)
  - **Subtotal:** `1750.0` | **Total (`UrgentPricing` +25%):** `2187.5` | **Estimated Days:** `15`
- **ORD3** (`Mariam` | Normal | Status: `In Progress` | Assigned to `Sara`):
  - `SuitItem(threePiece=true, id="ITM-104", basePrice=650, fabricFromShop=true)` -> `1250.0` (9 days)
  - **Subtotal:** `1250.0` | **Total (`StandardPricing`):** `1250.0` | **Estimated Days:** `9`
- **ORD4** (`Salma` | Urgent | Status: `Pending` | Assigned to `Sara`):
  - `AlterationItem(type="shortening", id="ITM-105", basePrice=50, fabricFromShop=false)` -> `50.0` (2 days)
  - `AlterationItem(type="waist fitting", id="ITM-106", basePrice=70, fabricFromShop=false)` -> `70.0` (2 days)
  - `SuitItem(threePiece=false, id="ITM-107", basePrice=500, fabricFromShop=true)` -> `700.0` (7 days)
  - **Subtotal:** `820.0` | **Total (`UrgentPricing` +25%):** `1025.0` | **Estimated Days:** `11`

### 3. Expected Summary & Persistence Verification
- **Tailor Assignments (`TailorPro`):** `Raghad` has `2` assigned orders (`1` active: `ORD1 [Pending]`, `1` delivered: `ORD2 [Delivered]`), and `Sara` has `2` assigned orders (`2` active: `ORD3 [In Progress]`, `ORD4 [Pending]`).
- **Manager Totals:** `4` total orders, `2` urgent orders (`ORD2`, `ORD4`), `2` Pending, `1` In Progress, `1` Delivered, and **Total Revenue = `5362.5`**.
- **Persistence (`TailorProDB`):** Saves all 4 orders with customers, measurements, tailors, and garment items via `OrderDatabaseStorage.saveOrders(...)` and reloads them via `OrderDatabaseStorage.loadOrders()` with matching details and prices.
- **Exception Checks:** Confirms `InvalidOrderDataException` is thrown for missing order IDs, duplicate order IDs, updating non-existent orders, and `null` `Order`, `GarmentItem`, or `Tailor` arguments.