# TailorPro

**TailorPro** is a Java object-oriented management application for tailoring shops, built with Apache NetBeans and Maven. It models customers and body measurements, tailors and active workload tracking, polymorphic garment items with dynamic pricing and estimated completion days, strategy-based order pricing, custom validation exceptions, text-file persistence, and JUnit 5 unit tests.

## Project Architecture & Packages

* `com.mycompany.tailorpro` — Application entry point (`TailorPro`) running an end-to-end demonstration of all system features.
* `model` — Domain classes:
  * `Person` (base class) extended by `Customer` (with `Measurements`) and `Tailor` (with specialty and active order count).
  * `GarmentItem` (abstract base class) extended by `SuitItem`, `AlterationItem`, `DressItem`, and `EveningDress` (extending `DressItem`).
  * `Order` — Manages customer, measurements, assigned tailor, garment items, status (`Pending`, `In Progress`, `Delivered`), urgency flag, and pricing calculation.
* `strategy` — Strategy design pattern for total order pricing:
  * `PricingStrategy` interface implemented by `StandardPricing` (1.0x subtotal) and `UrgentPricing` (1.25x subtotal).
* `manger` — `OrderManger` for adding orders, looking up by ID, updating status, querying by status or urgency, listing orders, and calculating total revenue.
* `exception` — `InvalidOrderDataException` custom checked exception for invalid or missing data, duplicate order IDs, and null references.
* `persistence` — `OrderFileStorage` for saving and loading orders and serialized garment items to/from text files (such as `orders.txt`).

## Requirements & Setup

* **Java:** JDK 27 (`<maven.compiler.release>27</maven.compiler.release>`)
* **Build Tool:** Apache Maven
* **IDE:** Apache NetBeans (or any Maven-compatible IDE / CLI)
* **Test Framework:** JUnit Jupiter (`5.10.2`)

## Build, Run, and Test

### In Apache NetBeans
1. Open the **TailorPro** Maven project.
2. Right-click the project and select **Clean and Build** (or **Build**).
3. Run `TailorPro.java` (**Run File**) to execute the full console scenario and write/read `orders.txt`.
4. Run `OrderSystemTest.java` (**Test File**) to execute the JUnit 5 test suite.

### Via Command Line (Maven)

```
mvn clean test-compile
mvn exec:java
mvn test
```

## Sample Data & Verification Flow

### 1. Tailor & Customers
* **Tailor:** `Raghad` (ID: `2`, Phone: `0100`, Specialty: `Dresses & Tailoring`, Initial Active Orders: `0`)
* **Customers & Measurements (`chest, waist, hip, sleeve, length`):**
  * `Nada` (ID: `21`, Phone: `0120`) — `Measurements(90, 72, 96, 60, 140)`
  * `Doha` (ID: `22`, Phone: `0101`) — `Measurements(80, 22, 55, 70, 100)`

### 2. Sample Orders & Pricing Breakdown
* **ORD1** (`Nada` | Normal | Status: `Pending` | Assigned to `Raghad`):
  * `DressItem(specialDesign=false, id="ITM-21", basePrice=350, fabricFromShop=true)` -> `950.0` (6 days)
  * `AlterationItem(type="hemming", id="ITM-22", basePrice=40, fabricFromShop=false)` -> `40.0` (2 days)
  * **Subtotal:** `990.0` | **Total (`StandardPricing`):** `990.0` | **Estimated Days:** `8`
* **ORD2** (`Doha` | Urgent | Status: `Delivered` | Assigned to `Raghad`):
  * `AlterationItem(type="fitting", id="ITM-23", basePrice=100, fabricFromShop=false)` -> `100.0` (2 days)
  * `EveningDress(lined=true, specialDesign=false, id="ITM-24", basePrice=700, fabricFromShop=true)` -> `1400.0` (7 days)
  * **Subtotal:** `1500.0` | **Total (`UrgentPricing` +25%):** `1875.0` | **Estimated Days:** `9`
* **ORD3** (`Nada` | Toggled to Urgent via `setUrgent(true)` | Status: `In Progress` | Assigned to `Raghad`):
  * `SuitItem(threePiece=false, id="ITM-25", basePrice=500, fabricFromShop=true)` -> `1100.0` (7 days)
  * `DressItem(specialDesign=true, id="ITM-26", basePrice=450, fabricFromShop=false)` -> `750.0` (8 days)
  * **Subtotal:** `1850.0` | **Total (`UrgentPricing` +25%):** `2312.5` | **Estimated Days:** `15`

### 3. Expected Summary & Persistence Verification
* **Tailor Active Workload:** Starts at `3` after assigning `ORD1`-`ORD3`, drops to `2` once after `ORD2` is marked `"Delivered"` (duplicate `"Delivered"` updates do not decrement again).
* **Manager Totals:** `3` total orders, `2` urgent orders (`ORD2`, `ORD3`), `1` Pending, `1` In Progress, `1` Delivered, and **Total Revenue = `5177.5`**.
* **Persistence (`orders.txt`):** Saves all 3 orders with serialized garment items and reloads them into a fresh `OrderManger` instance with identical subtotals, final prices, and estimated days.
* **Exception Checks:** Confirms `InvalidOrderDataException` is thrown for missing order IDs, duplicate order IDs, updating non-existent orders, and `null` `Order`, `GarmentItem`, or `Tailor` arguments.