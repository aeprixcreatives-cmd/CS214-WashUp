# Software Requirements Specification (SRS)

**Project Title:** WashUp - Laundry Order & Pickup Manager  
**Course:** CS 214 - Object-Oriented Programming  
**Program & Section:** BSCS 2A, AY 2026-2027  
**Institution:** College of Computer Studies, Camarines Sur Polytechnic Colleges (CSPC)  
**Course Instructor:** Allan O. Ibo, Jr., MSc  
**Team Name:** CleanCommit  
**Team Members:**
- John Carl Arcenal (GUI Developer)
- Ivan Isaac Laganzon (Model Developer)
- Maynard Josh Manaog (Storage and Exceptions Developer)
- John Rey Cabal (Documentation and Quality Lead)

**Version:** 1.1 (Final - Matches Delivered Codebase)  
**Date:** December 6, 2026  

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional behavior, non-functional quality rules, object-oriented design, user interface layout, and data storage schema for **WashUp**, a desktop laundry order and pickup management application built with JDK 21 LTS and Java Swing. It serves as the team's engineering blueprint before implementation and will be updated at the end of development so that the final SRS matches the delivered codebase exactly.

### 1.2 Scope
**In Scope:**
- Recording incoming laundry drop-offs across three service categories: **Wash-Dry-Fold**, **Dry Clean**, and **Comforter**.
- Tracking each order through a three-stage lifecycle: `RECEIVED` -> `READY` -> `CLAIMED`.
- Computing service prices polymorphically by category, with optional pickup discounts (`0%`, `10%`, `20%`).
- Searching and filtering orders by Order ID, customer name, service type, or status.
- Editing non-claimed orders, deleting orders with confirmation, viewing an append-only activity log, and viewing a summary revenue report.
- Persisting order records and activity logs to local CSV text files (`data/orders.csv` and `data/activity_log.csv`), recovering gracefully from damaged CSV lines, and exporting CSV backups.

**Out of Scope:**
- Internet connectivity, cloud syncing, online customer portals, or SMS notifications.
- External databases (such as MySQL or SQLite) or external third-party Java libraries/frameworks.
- User authentication/password storage, barcode printer hardware integration, or multi-user concurrent file locking.
- Real customer personal data (only fictional test data is stored and demonstrated).

### 1.3 Definitions and Acronyms
- **SRS:** Software Requirements Specification.
- **OOP:** Object-Oriented Programming (Encapsulation, Inheritance, Polymorphism, Abstraction).
- **GUI:** Graphical User Interface (built with standard `javax.swing` and `java.awt`).
- **CSV:** Comma-Separated Values plain-text file format.
- **Wash-Dry-Fold (WDF):** Standard weight-based laundry service charged per kilogram (PHP 35.00/kg, minimum 3.0 kg load).
- **Dry Clean (DCN):** Piece-based delicate garment cleaning charged per garment (PHP 120.00/piece plus PHP 30.00 handling fee).
- **Comforter (CMF):** Tiered blanket cleaning charged by bed size (`SINGLE`, `QUEEN`, or `KING`).

### 1.4 References
1. Allan O. Ibo, Jr., MSc. *CS 214 Final Project: Desktop GUI Application Assignment Specification*, CSPC, AY 2026-2027.
2. Oracle Corporation. *Java Platform, Standard Edition 21 API Specification (JDK 21 LTS)*, `javax.swing`, `java.io`, `java.nio.file`.
3. Republic of the Philippines. *Data Privacy Act of 2012 (Republic Act No. 10173)* - fictional test data policy.

---

## 2. Overall Description

### 2.1 Product Perspective
Many neighborhood laundry shops still track customer baskets in paper logbooks, making it slow to check whether a load is still washing, sitting on the pickup rack, or already paid, and easy to miscalculate fees. **WashUp** replaces the paper counter logbook with a lightweight, standalone desktop GUI application that keeps business rules, file persistence, and Swing windows cleanly separated.

### 2.2 User Classes and Characteristics
1. **Front-Desk Staff:** Handles day-to-day counter operations: logging new drop-off orders, searching for customer baskets, editing typos before claim, marking finished loads as `READY`, and processing `Pay & Claim` pickups. Needs clear inline validation and quick status feedback without technical jargon.
2. **Shop Owner / Administrator:** Performs all front-desk operations plus administrative oversight: reviewing the `Summary Report` (revenue by service category, collected vs. pending balances, top orders), auditing the `Activity Log`, deleting erroneous entries, inspecting damaged-file warnings, and exporting CSV backups.

### 2.3 Operating Environment
- **Runtime:** Java Development Kit (JDK) 21 LTS (`java` and `javac` 21).
- **GUI Toolkit:** Standard Java Swing (`javax.swing`) using the native OS Look and Feel.
- **Operating Systems:** Windows 10/11, macOS, or Linux desktop with a standard display (`1024x768` or higher).
- **Storage:** Local filesystem relative to the project working directory (`data/orders.csv` and `data/activity_log.csv`).

### 2.4 Design and Implementation Constraints
- Must use **only** standard JDK 21 classes (zero external JARs, zero third-party frameworks, zero testing libraries).
- All data must be stored in plain text CSV files read via `BufferedReader` and written via `BufferedWriter` inside `try-with-resources`.
- GUI windows must remain thin: no file I/O and no pricing/transition business rules inside Swing classes.
- All sample records, names, and screenshots must use fictional data only.

### 2.5 Assumptions and Dependencies
- Only one staff member runs the application against a given `data/` folder at a time.
- Customers and order notes do not contain raw commas (commas are rejected by input validation to protect CSV structure).
- System dates and timestamps rely on the host computer's local clock (`LocalDate` / `LocalDateTime`).

---

## 3. Specific Requirements

### 3.1 Functional Requirements (FR)

| ID | Functional Requirement ("shall" statement) | Priority |
| :--- | :--- | :--- |
| **FR-01** | The system shall allow users to create a new laundry order of type Wash-Dry-Fold (`WDF`), Dry Clean (`DCN`), or Comforter (`CMF`) with an Order ID, customer name, and type-specific detail. | High |
| **FR-02** | The system shall reject any new order whose Order ID already exists in storage by throwing `DuplicateOrderIdException` and displaying a clear dialog message. | High |
| **FR-03** | The system shall validate all order inputs (Order ID matching `[A-Z]{3}-[0-9]{3}`, non-empty comma-free customer name, weight `0.5-100.0 kg`, garment count `1-100`, or valid size tier `SINGLE`/`QUEEN`/`KING`) and show inline error messages without closing the dialog. | High |
| **FR-04** | The system shall display all stored laundry orders in a sortable table showing Order ID, Service Type, Customer Name, Spec Details, Computed Total (PHP), and Status. | High |
| **FR-05** | The system shall allow users to search orders case-insensitively by matching Order ID, customer name, or service type. | High |
| **FR-06** | The system shall allow users to filter the order list by lifecycle status (`All`, `RECEIVED`, `READY`, `CLAIMED`). | Medium |
| **FR-07** | The system shall allow users to edit the customer name and type-specific detail of any `RECEIVED` or `READY` order while keeping its Order ID (`final`) and Service Type locked. | High |
| **FR-08** | The system shall reject attempts to edit an order whose status is already `CLAIMED` by throwing `OrderAlreadyClaimedException`. | High |
| **FR-09** | The system shall allow users to delete an existing order after confirming the action in a confirmation dialog. | High |
| **FR-10** | The system shall allow users to transition an order from `RECEIVED` to `READY` and shall reject invalid transitions (such as marking an already `READY` or `CLAIMED` order as ready) via `InvalidStatusTransitionException`. | High |
| **FR-11** | The system shall allow users to pay and claim a `READY` order with an optional discount preset (`0%`, `10%`, `20%`) using overloaded payment methods (`markPaid()` and `markPaid(double)`), updating status to `CLAIMED`. | High |
| **FR-12** | The system shall compute base and final order totals polymorphically across `WashDryFoldOrder`, `DryCleanOrder`, and `ComforterOrder` without type-checking in the service or GUI layers. | High |
| **FR-13** | The system shall display a Summary Report showing polymorphic order counts, expected revenue, and average value per service type, collected vs. pending totals, and the top 5 orders sorted via `Comparable`. | Medium |
| **FR-14** | The system shall append every `CREATE`, `READY`, `CLAIM`, and `DELETE` action with a timestamp to `data/activity_log.csv` and display those entries in the Activity Log screen. | Medium |
| **FR-15** | The system shall persist all orders to `data/orders.csv` after every add, edit, status change, claim, or delete using `BufferedWriter` inside `try-with-resources`, and start cleanly with an empty list if `data/orders.csv` does not yet exist. | High |
| **FR-16** | The system shall skip damaged lines in `data/orders.csv` at startup without crashing, report the exact skipped line numbers and reasons to the user, and allow exporting a CSV backup copy via a file chooser. | High |

### 3.2 Use Cases

![WashUp Use Case Diagram](docs/diagrams/use_case_diagram.svg)

#### Use Case Specification 1: UC-01 Add New Laundry Order

| Field | Specification |
| :--- | :--- |
| **ID & Name** | UC-01: Add New Laundry Order |
| **Primary Actor** | Front-Desk Staff (also available to Shop Owner / Admin) |
| **Goal** | Record a new customer laundry drop-off and persist it to disk. |
| **Preconditions** | WashUp is running and `MainWindow` is displayed. |
| **Main Success Scenario** | 1. User clicks `New Order` on `MainWindow`.<br>2. System opens `OrderDialog` in Add mode with live fee preview.<br>3. User selects Service Type (`Wash-Dry-Fold`, `Dry Clean`, or `Comforter`), enters Order ID, Customer Name, and type-specific detail, then clicks `Save`.<br>4. System validates fields through `Validator`, creates the concrete `LaundryOrder` subclass via `OrderFactory`, adds it through `OrderStore`, saves `data/orders.csv`, and appends a `CREATE` entry to `data/activity_log.csv`.<br>5. System closes `OrderDialog`, refreshes the table, and updates the bottom status bar. |
| **Alternative / Exception Flows** | **3a. Invalid field input:** `Validator` throws `InvalidOrderDataException`. System displays a red inline message inside `OrderDialog` and keeps the dialog open so typed values are preserved.<br> **4a. Duplicate Order ID:** `OrderStore` throws `DuplicateOrderIdException`. System shows the duplicate ID error inside `OrderDialog` without saving. |
| **Postconditions** | New order exists in memory and `data/orders.csv` with status `RECEIVED` and `paid = false`. |
| **Related Requirements** | FR-01, FR-02, FR-03, FR-12, FR-14, FR-15, NFR-01, NFR-04 |

#### Use Case Specification 2: UC-05 Mark Order Ready

| Field | Specification |
| :--- | :--- |
| **ID & Name** | UC-05: Mark Order Ready |
| **Primary Actor** | Front-Desk Staff (also available to Shop Owner / Admin) |
| **Goal** | Update a washed and folded order from `RECEIVED` to `READY` for customer pickup. |
| **Preconditions** | At least one order exists in `MainWindow` table. |
| **Main Success Scenario** | 1. User selects a `RECEIVED` order row in `orderTable` and clicks `Mark Ready`.<br>2. System calls `LaundryService.markReady(orderId)`.<br>3. Order transitions from `RECEIVED` to `READY`, `OrderStore.save()` persists `data/orders.csv`, and `ActivityLog.record()` logs `READY`.<br>4. Table refreshes with `READY` styling and the status bar displays confirmation feedback. |
| **Alternative / Exception Flows** | **1a. No row selected:** System shows a friendly information dialog asking the user to select an order.<br> **2a. Order is already `READY` or `CLAIMED`:** Service throws `InvalidStatusTransitionException`; `MainWindow` catches it and displays a clear error dialog. |
| **Postconditions** | Order status is `READY` on disk and logged in `data/activity_log.csv`. |
| **Related Requirements** | FR-10, FR-14, FR-15, NFR-01, NFR-02 |

#### Use Case Specification 3: UC-06 Pay & Claim Order

| Field | Specification |
| :--- | :--- |
| **ID & Name** | UC-06: Pay & Claim Order |
| **Primary Actor** | Front-Desk Staff (also available to Shop Owner / Admin) |
| **Goal** | Apply any eligible discount, collect payment, and release a `READY` order as `CLAIMED`. |
| **Preconditions** | Selected order has status `READY` and `paid == false`. |
| **Main Success Scenario** | 1. User selects a `READY` order and clicks `Pay & Claim`.<br>2. System opens `ClaimPaymentDialog` showing order details, base cost, discount dropdown (`0%`, `10%`, `20%`), and final amount due.<br>3. User selects the discount preset (optional) and clicks `Confirm Pay & Claim`.<br>4. System invokes `order.markPaid()` (when `0%`) or `order.markPaid(discountPercent)` (when `> 0%`), updates status to `CLAIMED`, saves `data/orders.csv`, and logs `CLAIM` to `data/activity_log.csv`.<br>5. Dialog closes and `MainWindow` shows confirmation with final amount paid. |
| **Alternative / Exception Flows** | **1a. Order is `RECEIVED` (not ready yet):** System throws `InvalidStatusTransitionException` and notifies the user to mark the order `READY` first.<br> **1b. Order is already `CLAIMED`:** System throws `OrderAlreadyClaimedException` and shows a friendly dialog.<br> **3a. User clicks `Cancel`:** No changes are saved. |
| **Postconditions** | Order is marked `paid = true`, `status = CLAIMED`, and recorded in `data/orders.csv` and `data/activity_log.csv`. |
| **Related Requirements** | FR-11, FR-12, FR-14, FR-15, NFR-01, NFR-02 |

#### Use Case Specification 4: UC-08 Export CSV Backup

| Field | Specification |
| :--- | :--- |
| **ID & Name** | UC-08: Export CSV Backup |
| **Primary Actor** | Shop Owner / Administrator |
| **Goal** | Save a dated backup copy of the active orders CSV to a user-chosen location. |
| **Preconditions** | `MainWindow` is open. |
| **Main Success Scenario** | 1. User clicks `Backup CSV` in the bottom bar.<br>2. System opens a `JFileChooser` save dialog pre-filled with a dated filename (e.g., `orders_backup_2026-12-06.csv`).<br>3. User picks a folder and confirms.<br>4. System writes a clean CSV snapshot via `FileOrderStore.exportBackup(Path)` using `BufferedWriter` with `try-with-resources`.<br>5. Status bar confirms backup completion. |
| **Alternative / Exception Flows** | **3a. User cancels file chooser:** Operation aborts cleanly with no side effects.<br> **4a. Destination is read-only or fails I/O:** System catches `IOException` / `LaundryException` and displays a friendly error dialog without crashing. |
| **Postconditions** | A valid CSV backup file exists at the chosen path without modifying active data. |
| **Related Requirements** | FR-16, NFR-01, NFR-02 |

### 3.3 Non-Functional Requirements (NFR)

| ID | Category | Measurable Requirement |
| :--- | :--- | :--- |
| **NFR-01** | Persistence | All order additions, updates, status changes, claims, and deletions shall be saved to `data/orders.csv` within 500 ms of the action and survive application restarts with zero data loss. |
| **NFR-02** | Reliability | The system shall never terminate abnormally or expose Java stack traces in the GUI; 100% of invalid user inputs and damaged CSV lines shall be caught and reported with human-readable messages. |
| **NFR-03** | Performance | The system shall filter and display search results across up to 1,000 stored order records in under 2.0 seconds on standard desktop hardware. |
| **NFR-04** | Usability | A first-time staff user shall be able to create a new laundry order in 5 or fewer interactions (click `New Order`, enter Type/ID/Name/Spec, click `Save`), supported by real-time fee previews, inline red validation errors, and non-intrusive single-line startup/status feedback. |
| **NFR-05** | Privacy & Ethics | In compliance with RA 10173 (Data Privacy Act of 2012), the application shall store only order metadata and fictional customer names in sample files, screenshots, and documentation, with zero real personal identifiers. |
| **NFR-06** | Maintainability | Source code shall maintain strict 4-layer separation (`model`, `exceptions`, `storage`, `service`, `gui`), with 100% of public classes and public methods documented with `/** ... */` Javadoc comments. |

---

## 4. System Architecture & Design

### 4.1 UML Class Diagram

![WashUp UML Class Diagram](docs/diagrams/uml_class_diagram.svg)

#### Architectural Layer Summary

| Package / Layer | Classes & Interfaces | Responsibility |
| :--- | :--- | :--- |
| `model` | `Payable` (interface), `OrderStatus` (enum), `LaundryOrder` (abstract, implements `Payable`, `Comparable<LaundryOrder>`), `WashDryFoldOrder`, `DryCleanOrder`, `ComforterOrder`, `Validator`, `OrderFactory` | Domain objects, pricing formulas, input rules, CSV serialization/deserialization. Knows nothing about GUI or files. |
| `exceptions` | `LaundryException` (base checked exception), `DuplicateOrderIdException`, `OrderNotFoundException`, `InvalidOrderDataException`, `OrderAlreadyClaimedException`, `InvalidStatusTransitionException` | Domain-specific checked exceptions for enforcing business rules and damaged-record reporting. |
| `storage` | `OrderStore` (interface), `MemoryOrderStore`, `FileOrderStore`, `ActivityLog` | Collection management and safe CSV persistence (`BufferedReader`/`BufferedWriter` in `try-with-resources`, atomic save, damaged-line recovery, backup export). |
| `service` | `LaundryService` | Orchestrates workflows (`create`, `update`, `markReady`, `claim`, `delete`), writes activity logs, and executes polymorphic loops over `List<LaundryOrder>`. |
| `gui` & `Main` | `Main`, `MainWindow`, `OrderDialog`, `ClaimPaymentDialog`, `ActivityLogDialog`, `SummaryReportDialog`, `WashUpTheme`, `WashUpQuotes` | Thin Swing presentation layer: reads user input, calls `LaundryService`, applies Fresh Laundry Teal UI styling and startup quotes, renders tables/reports, and catches exceptions to display friendly messages. |

### 4.2 Swing UI Wireframes

#### Screen 1: MainWindow (Dashboard)

![MainWindow Wireframe](docs/diagrams/wireframe_main_window.svg)

| Component Name | Swing Type | Behavior |
| :--- | :--- | :--- |
| `startupQuoteLabel` | `JLabel` | Displays one random, lighthearted laundry quote on application launch without cluttering the workspace. |
| `searchField` | `JTextField` | Accepts partial text to search by Order ID, customer name, or service type; pressing `Enter` triggers search. |
| `statusFilterCombo` | `JComboBox<String>` | Filters table rows by `All Orders`, `RECEIVED`, `READY`, or `CLAIMED`. |
| `searchButton` / `showAllButton` | `JButton` | `Search` applies text + status filter; `Show All` resets both filters and reloads all orders. |
| `orderTable` | `JTable` | Displays 6 sortable columns (`Order ID`, `Service Type`, `Customer`, `Details`, `Total`, `Status`) with subtle zebra striping and double-click to open Edit. |
| `newOrderButton` / `editButton` / `deleteButton` | `JButton` | Opens `OrderDialog` in Add/Edit mode, or prompts confirmation before deleting the selected row. |
| `markReadyButton` / `claimButton` | `JButton` | Transitions `RECEIVED` -> `READY`, or opens `ClaimPaymentDialog` for `READY` orders. |
| `summaryButton` / `historyButton` | `JButton` | Opens `SummaryReportDialog` or `ActivityLogDialog`. |
| `statusBarLabel` / `backupButton` | `JLabel` / `JButton` | Displays live counts, unpaid balance, and brief feedback notes; `Backup CSV` opens `JFileChooser`. |

#### Screen 2: OrderDialog (Add and Edit Order)

![OrderDialog Wireframe](docs/diagrams/wireframe_order_dialog.svg)

| Component Name | Swing Type | Behavior |
| :--- | :--- | :--- |
| `serviceTypeCombo` | `JComboBox<String>` | Switches between `Wash-Dry-Fold`, `Dry Clean`, and `Comforter`, updating spec label/input hints; locked in Edit mode. |
| `orderIdField` | `JTextField` | Accepts ID formatted like `WDF-001`; locked (read-only) in Edit mode because `orderId` is `final`. |
| `customerNameField` | `JTextField` | Accepts customer full name (required, no commas). |
| `specField` / `sizeTierCombo` | `JTextField` / `JComboBox` | Accepts weight (`kg`) for Wash-Dry-Fold, garment count (`int`) for Dry Clean, or bed size (`SINGLE`/`QUEEN`/`KING`) for Comforter. |
| `estimatedTotalLabel` | `JLabel` | Recomputes and displays the estimated PHP total live as the user types or changes service type. |
| `errorLabel` | `JLabel` | Displays clear inline red validation messages while keeping the dialog open. |
| `saveButton` / `cancelButton` | `JButton` | Validates and persists order via `LaundryService`, or closes without saving. |

#### Screen 3: ClaimPaymentDialog (Pay & Claim)

![ClaimPaymentDialog Wireframe](docs/diagrams/wireframe_claim_dialog.svg)

| Component Name | Swing Type | Behavior |
| :--- | :--- | :--- |
| `orderHeaderLabel` | `JLabel` | Displays the selected Order ID, service summary, and customer name. |
| `discountCombo` | `JComboBox<String>` | Allows selecting `Regular (0%)`, `Student / Loyal (10%)`, or `Senior / PWD (20%)`. |
| `baseCostLabel` / `discountValueLabel` / `finalDueLabel` | `JLabel` | Updates base cost, discount deduction, and final PHP amount due live when `discountCombo` changes. |
| `confirmClaimButton` / `cancelButton` | `JButton` | Invokes `LaundryService.claimOrder(id, discountPct)` or cancels without modifying the order. |

#### Screen 4: ActivityLogDialog (Audit History)

![ActivityLogDialog Wireframe](docs/diagrams/wireframe_history_dialog.svg)

| Component Name | Swing Type | Behavior |
| :--- | :--- | :--- |
| `historyTable` | `JTable` | Displays read-only sortable history rows from `data/activity_log.csv` (`Timestamp`, `Action`, `Order ID`, `Service`, `Customer`, `Amount`, `Note`). |
| `closeButton` | `JButton` | Closes the dialog and returns focus to `MainWindow`. |

#### Screen 5: SummaryReportDialog (Analytics & Top Orders)

![SummaryReportDialog Wireframe](docs/diagrams/wireframe_summary_dialog.svg)

| Component Name | Swing Type | Behavior |
| :--- | :--- | :--- |
| `categoryTable` | `JTable` | Displays order count, expected total, and average value per service type computed via polymorphic loop. |
| `totalsSummaryLabel` | `JLabel` | Displays total collected revenue (`CLAIMED`) vs. total pending balance (`RECEIVED` + `READY`). |
| `topOrdersArea` | `JTextArea` | Lists the top 5 highest-value orders sorted using `LaundryOrder.compareTo(...)`. |
| `closeButton` | `JButton` | Closes the dialog and returns focus to `MainWindow`. |

### 4.3 Screen Navigation Map

![WashUp Screen Navigation Map](docs/diagrams/navigation_map.svg)

**Navigation Rules:**
- Every secondary dialog (`OrderDialog`, `ClaimPaymentDialog`, `ActivityLogDialog`, `SummaryReportDialog`, confirmation dialogs, and `JFileChooser`) is launched modally from `MainWindow` and returns cleanly to `MainWindow` on save, confirm, or cancel.
- If `data/orders.csv` contains damaged lines at startup, a non-blocking warning dialog lists all skipped line numbers before transferring directly to `MainWindow`. There are zero dead ends and zero unreachable screens.

### 4.4 Data Dictionary and File Schema

#### File 1: `data/orders.csv` (Primary Order Persistence)

| Column # | Field Name | Java Type | Format / Limits | Sample Fake Value |
| :--- | :--- | :--- | :--- | :--- |
| 1 | `serviceType` | `String` | `WDF`, `DCN`, or `CMF` | `WDF` |
| 2 | `orderId` | `String` (`final`) | Matches `^[A-Z]{3}-[0-9]{3}$`, unique | `WDF-001` |
| 3 | `customerName` | `String` | 2-60 chars, non-blank, no commas | `Marco Santos` |
| 4 | `specValue` | `double` / `int` / `String` | `WDF`: `0.5-100.0`; `DCN`: `1-100`; `CMF`: `SINGLE`/`QUEEN`/`KING` | `5.5` |
| 5 | `status` | `OrderStatus` | `RECEIVED`, `READY`, or `CLAIMED` | `READY` |
| 6 | `paid` | `boolean` | `true` or `false` (must be `true` if `CLAIMED`) | `false` |
| 7 | `discountPercent` | `double` | `0.0`, `10.0`, or `20.0` (`0.0-50.0` allowed) | `0.0` |
| 8 | `amountPaid` | `double` | `>= 0.0` (`0.00` when unpaid) | `0.00` |
| 9 | `createdDate` | `LocalDate` | ISO-8601 `yyyy-MM-dd` | `2026-12-01` |

**Sample Lines (`data/orders.csv` - Fictional Data Only):**
```csv
WDF,WDF-001,Marco Santos,5.5,READY,false,0.0,0.00,2026-12-01
DCN,DCN-001,Elena Reyes,2,RECEIVED,false,0.0,0.00,2026-12-02
CMF,CMF-001,Carlo Mendoza,QUEEN,CLAIMED,true,10.0,216.00,2026-12-02
WDF,WDF-002,Bea Navarro,3.0,READY,false,0.0,0.00,2026-12-03
DCN,DCN-002,Paolo Villanueva,3,RECEIVED,false,0.0,0.00,2026-12-04
```

#### File 2: `data/activity_log.csv` (Append-Only Audit Log)

| Column # | Field Name | Java Type | Format / Limits | Sample Fake Value |
| :--- | :--- | :--- | :--- | :--- |
| 1 | `timestamp` | `LocalDateTime` | `yyyy-MM-dd HH:mm` | `2026-12-01 09:15` |
| 2 | `action` | `String` | `CREATE`, `EDIT`, `READY`, `CLAIM`, `DELETE` | `CREATE` |
| 3 | `orderId` | `String` | Order ID associated with event | `WDF-001` |
| 4 | `serviceType` | `String` | `Wash-Dry-Fold`, `Dry Clean`, `Comforter` | `Wash-Dry-Fold` |
| 5 | `customerName` | `String` | Fictional customer name | `Marco Santos` |
| 6 | `amount` | `double` | Monetary total formatted `0.00` | `192.50` |
| 7 | `note` | `String` | Short comma-free description | `5.5 kg drop-off` |

**Sample Lines (`data/activity_log.csv` - Fictional Data Only):**
```csv
2026-12-01 09:15,CREATE,WDF-001,Wash-Dry-Fold,Marco Santos,192.50,5.5 kg drop-off
2026-12-01 16:30,READY,WDF-001,Wash-Dry-Fold,Marco Santos,192.50,Marked ready for pickup
2026-12-02 10:00,CREATE,CMF-001,Comforter,Carlo Mendoza,240.00,Queen size comforter
2026-12-02 14:10,READY,CMF-001,Comforter,Carlo Mendoza,240.00,Marked ready for pickup
2026-12-02 17:45,CLAIM,CMF-001,Comforter,Carlo Mendoza,216.00,Claimed with 10.0% discount
```

#### File 3: `data/orders_damaged_sample.csv` (Deliberate Damaged-Line Test Fixture)

```csv
WDF,WDF-001,Marco Santos,5.5,READY,false,0.0,0.00,2026-12-01
WDF,WDF-002,Bea Navarro,five_kilos,RECEIVED,false,0.0,0.00,2026-12-03
CORRUPTED_LINE_WITHOUT_COLUMNS
DCN,DCN-001,Elena Reyes,-4,RECEIVED,false,0.0,0.00,2026-12-02
WDF,WDF-001,Duplicate Copy,4.0,RECEIVED,false,0.0,0.00,2026-12-04
IRON,IRN-001,Unknown Type,5,RECEIVED,false,0.0,0.00,2026-12-04
```

---

## Appendix A: Glossary

- **Atomic Save:** Writing updated CSV contents to a temporary file first and replacing the target file once writing succeeds, preventing partial-file corruption.
- **Comforter Tier:** Predefined blanket size (`SINGLE`, `QUEEN`, `KING`) used by `ComforterOrder` to determine fixed pricing.
- **Damaged Line:** Any row in `data/orders.csv` with missing columns, invalid number formats, invalid status flags, unknown service types, or duplicate Order IDs.
- **Encapsulation:** Keeping class fields `private` and enforcing invariants through constructors and validating setters.
- **Overloading:** Providing multiple methods with the same name and different parameter lists (e.g., `Payable.markPaid()` and `Payable.markPaid(double discountPercent)`).
- **Overriding (`@Override`):** Subclasses providing specialized implementations of `LaundryOrder` abstract methods (`computeBaseCost()`, `serviceType()`, `specSummary()`, `setSpec()`).
- **Polymorphic Loop:** Iterating over `List<LaundryOrder>` and invoking `computeTotal()` so Java dynamically calls each concrete subclass's pricing logic at runtime.
- **Thin Window:** A Swing frame or dialog that strictly handles UI input/output and delegates business rules and file persistence to service and storage classes.
- **Traceability Matrix:** Appendix B mapping every SRS requirement ID to its implementing code and verification test.
- **Try-with-Resources:** Java `try (BufferedReader ...)` / `try (BufferedWriter ...)` block guaranteeing streams close automatically even when exceptions occur.

---

## Appendix B: Requirements Traceability Matrix

*(Verified against the completed WashUp codebase, `ConsoleTests` 56/56 PASS suite, `javadoc -public -Xdoclint:all`, and live Swing execution on December 6, 2026.)*

| Req ID | Short Description | Implemented In (Class & Method) | Verification Test | Status |
| :--- | :--- | :--- | :--- | :--- |
| FR-01 | Create WDF, DCN, CMF orders | `OrderDialog`, `OrderFactory.create()`, `LaundryService.createOrder()` | `ConsoleTests.testOverloadedPayAndStatusLifecycle()` & `testServiceWorkflowAndEditRollback()` | Done |
| FR-02 | Reject duplicate Order ID | `MemoryOrderStore.add()`, `DuplicateOrderIdException` | `ConsoleTests.testCustomExceptions()` | Done |
| FR-03 | Validate fields & inline errors | `Validator`, `InvalidOrderDataException`, `OrderDialog` | `ConsoleTests.testValidatorAndEncapsulation()` | Done |
| FR-04 | Display orders in sortable JTable | `MainWindow.orderTable`, `TableRowSorter`, `WashUpTheme.styleTable()` | Live GUI launch & `screenshots/main_window.png` | Done |
| FR-05 | Search by ID, name, or type | `MemoryOrderStore.search()`, `MainWindow.refreshTable()` | `ConsoleTests.testThousandRecordSearchPerformance()` | Done |
| FR-06 | Filter by lifecycle status | `MemoryOrderStore.search(query, status)`, `MainWindow.statusFilterCombo` | `MemoryOrderStore.search()` & live GUI test | Done |
| FR-07 | Edit non-claimed order (locked ID/type) | `OrderDialog` (Edit mode), `LaundryService.updateOrder()` | `ConsoleTests.testServiceWorkflowAndEditRollback()` | Done |
| FR-08 | Reject edit on claimed order | `LaundryService.updateOrder()`, `OrderAlreadyClaimedException` | `ConsoleTests.testServiceWorkflowAndEditRollback()` & `testCustomExceptions()` | Done |
| FR-09 | Delete order with confirmation | `MainWindow.onDeleteOrder()`, `LaundryService.deleteOrder()` | `ConsoleTests.testServiceWorkflowAndEditRollback()` | Done |
| FR-10 | Mark `RECEIVED` -> `READY` | `LaundryService.markReady()`, `InvalidStatusTransitionException` | `ConsoleTests.testOverloadedPayAndStatusLifecycle()` & `testCustomExceptions()` | Done |
| FR-11 | Pay & claim with overloaded `markPaid` | `Payable.markPaid()`, `markPaid(double)`, `ClaimPaymentDialog` | `ConsoleTests.testOverloadedPayAndStatusLifecycle()` & `testServiceWorkflowAndEditRollback()` | Done |
| FR-12 | Polymorphic cost calculation | `LaundryOrder.computeBaseCost()`, `LaundryService.totalExpectedRevenue()` | `ConsoleTests.testInheritanceAndPolymorphism()` | Done |
| FR-13 | Summary report & Comparable top 5 | `LaundryService.buildCategorySummary()`, `topOrders()`, `SummaryReportDialog` | `ConsoleTests.testServiceWorkflowAndEditRollback()` & `testInheritanceAndPolymorphism()` | Done |
| FR-14 | Append-only activity log | `ActivityLog.record()`, `ActivityLogDialog` | `ConsoleTests.testServiceWorkflowAndEditRollback()` | Done |
| FR-15 | Save/load CSV & missing-file startup | `FileOrderStore.load()`, `FileOrderStore.save()` | `ConsoleTests.testFilePersistenceAndMissingStartup()` | Done |
| FR-16 | Skip damaged lines & export backup | `FileOrderStore.load()`, `exportBackup()`, `MainWindow` warning | `ConsoleTests.testDamagedCsvRecoveryAndBackup()` | Done |
| NFR-01 | Persist after every mutation | `LaundryService` & `FileOrderStore` atomic temp-file save | `ConsoleTests.testFilePersistenceAndMissingStartup()` | Done |
| NFR-02 | No crashes or raw stack traces | `MainWindow` & dialogs catching `LaundryException` | `ConsoleTests` (56/56 PASS) & GUI smoke test | Done |
| NFR-03 | Search <= 2s for 1,000 records | `MemoryOrderStore.search()` + `TableRowSorter` | `ConsoleTests.testThousandRecordSearchPerformance()` (< 110 ms) | Done |
| NFR-04 | <= 5 steps to add + live quote/feedback | `OrderDialog` + `WashUpQuotes` in `MainWindow` | Live GUI walkthrough & screenshots | Done |
| NFR-05 | Fictional data only (RA 10173) | `data/orders.csv`, `data/activity_log.csv`, `data/orders_damaged_sample.csv` | Manual data audit | Done |
| NFR-06 | 4-layer separation & full Javadocs | `model`, `exceptions`, `storage`, `service`, `gui` | `javac -Xlint:all -Werror` & `javadoc -public -Xdoclint:all` (exit 0) | Done |

---

## Appendix C: Team Roles, Peer Review Plan, and Code-Sharing Workflow

- **Chosen Code-Sharing Option:** **Option A (Git and GitHub)** using a private repository with `.gitignore` excluding `build/`, `dist/`, `out/`, `nbproject/private/`, `*.class`, and `sources.txt`, combined with daily dated zip backups for extra safety.
- **One-Owner-Per-File Rule:** Only the assigned file owner edits a `.java` file during a work session; every member pulls before editing and runs `ConsoleTests` before pushing.

| Team Member | Official Role | Primary Code & Doc Ownership | Peer Reviewer For |
| :--- | :--- | :--- | :--- |
| **John Carl Arcenal** | GUI Developer | `Main.java`, `MainWindow.java`, `ClaimPaymentDialog.java`, `SummaryReportDialog.java`, startup quotes & status feedback | Maynard Josh Manaog (`storage` & `service`) |
| **Ivan Isaac Laganzon** | Model Developer | `Payable.java`, `OrderStatus.java`, `LaundryOrder.java`, `WashDryFoldOrder.java`, `DryCleanOrder.java`, `ComforterOrder.java`, `Validator.java`, `OrderFactory.java` | John Carl Arcenal (`gui` layer) |
| **Maynard Josh Manaog** | Storage & Exceptions Developer | `exceptions/*` (`LaundryException` + 5 subclasses), `OrderStore.java`, `MemoryOrderStore.java`, `FileOrderStore.java`, `ActivityLog.java`, `LaundryService.java` | John Rey Cabal (`OrderDialog`, `ConsoleTests`) |
| **John Rey Cabal** | Documentation & Quality Lead | `OrderDialog.java`, `ActivityLogDialog.java`, `test/ConsoleTests.java`, `SRS.md`/`SRS.pdf`, UML & wireframe diagrams, `README.md`, Javadoc audit, Traceability Matrix | Ivan Isaac Laganzon (`model` layer) |
