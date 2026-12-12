# WashUp - Laundry Order & Pickup Manager

**Demo and walkthrough video:** [Watch on YouTube](https://youtu.be/EUHGyBySYfw) (`https://youtu.be/EUHGyBySYfw`)  
_The video is set to Public or Unlisted and was verified accessible without signing in._

## Team Information

| Member name | Role | Main parts written |
| :--- | :--- | :--- |
| John Carl Arcenal | GUI Developer | `Main`, `MainWindow`, `ClaimPaymentDialog`, `SummaryReportDialog`, `WashUpTheme`, `WashUpQuotes` |
| Ivan Isaac Laganzon | Model Developer | `model` package (`Payable`, `OrderStatus`, `LaundryOrder`, `WashDryFoldOrder`, `DryCleanOrder`, `ComforterOrder`, `Validator`, `OrderFactory`) |
| Maynard Josh Manaog | Storage and Exceptions Developer | `exceptions` package (`LaundryException` and 5 subclasses), `storage` package (`OrderStore`, `MemoryOrderStore`, `FileOrderStore`, `ActivityLog`), `LaundryService` |
| John Rey Cabal | Documentation and Quality Lead | `OrderDialog`, `ActivityLogDialog`, `test/ConsoleTests`, `SRS.md`/`SRS.pdf`, UML & wireframe diagrams, `README.md`, Javadoc audit |

**Course:** CS 214 - Object-Oriented Programming  
**Section and school year:** BSCS 2A, AY 2026-2027  
**Instructor:** Allan O. Ibo, Jr., MSc  
**Team name:** CleanCommit  
**GitHub repository:** https://github.com/aeprixcreatives-cmd/CS214-WashUp  

## About the Project

Neighborhood laundry counters often rely on paper notebooks to log incoming laundry bags, track which loads are ready for pickup, and compute total fees. **WashUp** replaces the paper logbook with a lightweight, standalone Java Swing desktop application styled in a clean Fresh Laundry Teal interface with lighthearted counter quotes (`"Pa-laba na!..."`) and helpful single-line status feedback. All records are stored locally in CSV text files so data survives restarts, damaged lines are safely skipped and reported, and business rules stay cleanly separated from the GUI.

## Features

- Add, view, search, filter by status, edit, and delete laundry orders across three service types: **Wash-Dry-Fold**, **Dry Clean**, and **Comforter**
- Full three-stage pickup lifecycle: `RECEIVED` -> `READY` -> `CLAIMED`
- Polymorphic price computation (weight-based with PHP 105.00 minimum floor, per-garment + handling fee, and size-tier pricing) with optional checkout discounts (`0%`, `10%`, `20%`)
- Sortable `JTable` with numeric PHP currency sorting, soft status badges, and double-click row editing
- Summary & Revenue Report (category breakdown + Top 5 orders sorted via `Comparable`) and append-only Activity Log
- Saves every change atomically to `data/orders.csv` via `BufferedWriter` and reloads on startup with damaged-line skipping and reporting
- One-click **Backup CSV** export and friendly inline/dialog validation messages (zero crashes or raw stack traces)

## OOP Concepts Used

| Concept | Where it is in the code |
| :--- | :--- |
| Encapsulation | Private fields, `final orderId` and `final createdDate`, and validating setters in `LaundryOrder`, `WashDryFoldOrder`, `DryCleanOrder`, and `ComforterOrder` backed by `Validator` |
| Inheritance | `WashDryFoldOrder`, `DryCleanOrder`, and `ComforterOrder` extend `LaundryOrder` and call `super(...)`; `FileOrderStore` extends `MemoryOrderStore`; 5 custom exceptions extend `LaundryException` |
| Polymorphism | `@Override` methods `computeBaseCost()`, `serviceType()`, `specSummary()`, `setSpec()`, and `toCsvSpec()` in each subclass; polymorphic loops in `LaundryService.totalExpectedRevenue()` and `buildCategorySummary()`; overloaded `Payable.markPaid()` / `markPaid(double)` and `LaundryService.claimOrder()` / `claimOrder(String, double)` |
| Abstract class | `LaundryOrder` (implements `Payable` and `Comparable<LaundryOrder>`), declaring abstract `typeCode()`, `serviceType()`, `computeBaseCost()`, `specSummary()`, `setSpec()`, and `toCsvSpec()` |
| Interface | `Payable` (implemented by `LaundryOrder`) and `OrderStore` (implemented by both `MemoryOrderStore` and `FileOrderStore`); `LaundryService` depends strictly on `OrderStore` |
| File handling | `FileOrderStore.load()` and `save()` use `BufferedReader` and `BufferedWriter` inside `try-with-resources` with atomic `.tmp` replacement; `ActivityLog.record()` appends events to `data/activity_log.csv` |
| Custom exceptions | `LaundryException` plus `DuplicateOrderIdException`, `OrderNotFoundException`, `InvalidOrderDataException`, `OrderAlreadyClaimedException`, and `InvalidStatusTransitionException` |

## Project Requirements Checklist

| ID | Requirement | Where it is met |
| :--- | :--- | :--- |
| T1 | At least 6 classes besides GUI | 8 types in `model`, 6 in `exceptions`, 4 in `storage`, 1 in `service` (19 non-GUI types) |
| T2 | Encapsulation | Private fields, validating setters via `Validator`, `final orderId` and `final createdDate` |
| T3 | Inheritance | `LaundryOrder` with 3 subclasses (`WashDryFoldOrder`, `DryCleanOrder`, `ComforterOrder`) |
| T4 | Polymorphism | `@Override computeBaseCost()`, overloaded `markPaid()`/`claimOrder()`/constructors, polymorphic loops in `LaundryService` |
| T5 | Abstraction | Abstract `LaundryOrder`; interfaces `Payable` and `OrderStore` (2 implementers: `MemoryOrderStore`, `FileOrderStore`) |
| T6, T7 | File persistence & robust loading | `FileOrderStore` & `ActivityLog` with `try-with-resources`, missing-file startup, and damaged-line skip + report |
| T8 | Exceptions | 6 custom exception types (`LaundryException` + 5 subclasses), `finally` temp cleanup + `try-with-resources` |
| T9 | Input validation | `Validator`, inline red validation in `OrderDialog`, friendly `JOptionPane` dialogs |
| T10 | GUI with at least 3 screens | 5 screens: `MainWindow`, `OrderDialog`, `ClaimPaymentDialog`, `ActivityLogDialog`, `SummaryReportDialog` |
| T11 | Documentation | `/** ... */` Javadoc on every public class and method (`javadoc -public -Xdoclint:all` passes cleanly), `SRS.pdf`, `README.md` |
| T12 | Standalone | Pure JDK 21 LTS and Java Swing only; zero external JARs |

## How to Run

**Requirements:** JDK 21 LTS (`java` and `javac` 21). Any IDE works (VS Code, NetBeans, or IntelliJ IDEA).

### Option 1: Quick Launch Script (Recommended)
Run from the `WashUp` project root folder so the program locates the `data/` directory:
- **Windows:**
  ```bat
  run.bat
  ```
- **macOS or Linux:**
  ```bash
  ./run.sh
  ```

### Option 2: In Your IDE (VS Code / NetBeans / IntelliJ)
1. Open the `WashUp` folder as your project, with `src/` configured as the source folder.
2. Ensure the project JDK is set to **JDK 21** and the working directory is the `WashUp` project root.
3. Run `Main` (`src/Main.java`).

### Option 3: From the Command Line Manually
**On Windows (Command Prompt):**
```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
java -cp out Main
```

**On macOS or Linux:**
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out Main
```

**Data file:** The program reads and writes `data/orders.csv` and `data/activity_log.csv`. If `data/orders.csv` does not exist on first run, WashUp starts cleanly with an empty list and creates the file when you save the first order.

### Running the Automated Console Tests
Run the zero-dependency test suite (`test/ConsoleTests.java`, **56 checks**):
- **Windows:** `run.bat test`
- **macOS / Linux:** `./run.sh test`

All 56 checks should print `[PASS]`.

## How to Use

### Screen 1: MainWindow (Dashboard)
![MainWindow screen](screenshots/main_window.png)

Shows all orders in a sortable table (`Order ID`, `Service Type`, `Customer Name`, `Details`, `Total (PHP)`, `Status`) with a rotating startup quote in the teal header and a live summary strip.

| Button / Control | What it does |
| :--- | :--- |
| **Search / Status / Show All** | Filters rows case-insensitively by Order ID, customer name, or service type, and/or lifecycle status |
| **+ New Order** | Opens `OrderDialog` to create a Wash-Dry-Fold, Dry Clean, or Comforter order |
| **Edit** *(or double-click row)* | Opens `OrderDialog` to update customer name or details on a `RECEIVED` or `READY` order |
| **Delete** | Prompts for confirmation, then removes the selected order and logs `DELETE` |
| **Mark Ready** | Advances a `RECEIVED` order to `READY` so it is ready on the pickup rack |
| **Pay & Claim** | Opens `ClaimPaymentDialog` for a `READY` order to apply a discount and mark it `CLAIMED` |
| **Summary** | Opens `SummaryReportDialog` with polymorphic category revenue and Top 5 orders |
| **Activity Log** | Opens `ActivityLogDialog` showing the full timestamped audit trail |
| **Backup CSV** | Exports a snapshot CSV backup using a file chooser |

### Screen 2: OrderDialog (Add & Edit)
![OrderDialog screen](screenshots/order_dialog.png)

Select the service type, enter the Order ID (`WDF-001` format) and customer name, and type the weight (`kg`), garment count, or comforter size (`SINGLE`, `QUEEN`, `KING`). The estimated PHP price updates live as you type. Invalid inputs show a red inline error message while keeping the dialog open. In Edit mode, Service Type and Order ID are locked.

### Screen 3: ClaimPaymentDialog (Pay & Claim)
![ClaimPaymentDialog screen](screenshots/claim_payment_dialog.png)

Displays the selected `READY` order, lets staff pick a discount preset (`0% Regular`, `10% Student / Loyal`, `20% Senior / PWD`), updates the net PHP amount live, and marks the order paid and claimed.

### Screen 4: ActivityLogDialog (Audit History)
![ActivityLogDialog screen](screenshots/activity_log_dialog.png)

Displays every `CREATE`, `EDIT`, `READY`, `CLAIM`, and `DELETE` event recorded in `data/activity_log.csv` (newest first) in a sortable read-only table.

### Screen 5: SummaryReportDialog (Polymorphic Analytics & Top 5)
![SummaryReportDialog screen](screenshots/summary_report_dialog.png)

Uses a polymorphic loop over `List<LaundryOrder>` to summarize order count, expected total, and average order value per service category, alongside collected vs. pending totals and the Top 5 orders sorted via `Comparable`.

## Data Files

| File | Contents | Sample line (fictional data) |
| :--- | :--- | :--- |
| `data/orders.csv` | One order per line (`serviceType,orderId,customerName,spec,status,paid,discountPct,amountPaid,createdDate`) | `WDF,WDF-001,Marco Santos,5.5,READY,false,0.0,0.00,2026-12-01` |
| `data/activity_log.csv` | Append-only audit events (`timestamp,action,orderId,serviceType,customerName,amount,note`) | `2026-12-01 09:15,CREATE,WDF-001,Wash-Dry-Fold,Marco Santos,192.50,5.5 kg drop-off` |
| `data/orders_damaged_sample.csv` | Deliberate damaged-line test fixture (1 valid line + 5 invalid lines) | `WDF,WDF-002,Bea Navarro,five_kilos,RECEIVED,false,0.0,0.00,2026-12-03` |

**Testing damaged-line recovery:** Back up `data/orders.csv`, copy `data/orders_damaged_sample.csv` over `data/orders.csv`, and launch `run.bat`. WashUp loads the valid row, skips the 5 damaged rows, and shows a warning dialog listing the exact skipped line numbers. Restore your original `data/orders.csv` afterward.

## Project Structure

```text
WashUp/
  src/
    Main.java
    model/
      Payable.java, OrderStatus.java, LaundryOrder.java,
      WashDryFoldOrder.java, DryCleanOrder.java, ComforterOrder.java,
      Validator.java, OrderFactory.java
    exceptions/
      LaundryException.java, DuplicateOrderIdException.java,
      OrderNotFoundException.java, InvalidOrderDataException.java,
      OrderAlreadyClaimedException.java, InvalidStatusTransitionException.java
    storage/
      OrderStore.java, MemoryOrderStore.java, FileOrderStore.java, ActivityLog.java
    service/
      LaundryService.java
    gui/
      MainWindow.java, OrderDialog.java, ClaimPaymentDialog.java,
      ActivityLogDialog.java, SummaryReportDialog.java,
      WashUpTheme.java, WashUpQuotes.java
  test/
    ConsoleTests.java
  data/
    orders.csv, activity_log.csv, orders_damaged_sample.csv
  docs/
    diagrams/ (8 vector SVG UML & wireframe diagrams)
  screenshots/
    main_window.png, order_dialog.png, claim_payment_dialog.png,
    activity_log_dialog.png, summary_report_dialog.png
  SRS.md, SRS.pdf
  README.md
  run.bat, run.sh, .gitignore
```

## Known Limitations

- There is no user login screen; anyone with desktop access to the workstation can operate the counter terminal.
- Single-user desktop concurrency: only one instance of WashUp should run against a `data/` folder at a time.
- Customer names and notes cannot contain raw commas (`,`) because commas serve as CSV delimiters; validation prevents or sanitizes commas automatically.
- Dates and timestamps rely on the local computer's system clock.

## Contribution Log

| Date | Member | What I did | Files or classes |
| :--- | :--- | :--- | :--- |
| Dec 6 | All Members | Finalized WashUp scope, 4-layer architecture, and Fresh Laundry Teal counter UI concept | `SRS.md` |
| Dec 6 | John Rey Cabal | Drafted SRS requirements, use cases, data dictionary, UML/wireframe SVG diagrams, and final traceability matrix | `SRS.md`, `SRS.pdf`, `docs/diagrams/*.svg` |
| Dec 6 | Ivan Isaac Laganzon | Implemented domain model hierarchy, `Payable`, `Validator`, `OrderFactory`, and `Comparable` sorting | `src/model/*.java` |
| Dec 6 | Maynard Josh Manaog | Implemented custom exceptions, `OrderStore`, `MemoryOrderStore`, `FileOrderStore` atomic save + damaged-line recovery, `ActivityLog`, and `LaundryService` | `src/exceptions/*.java`, `src/storage/*.java`, `src/service/LaundryService.java` |
| Dec 6 | John Carl Arcenal | Built `MainWindow`, `ClaimPaymentDialog`, `SummaryReportDialog`, `WashUpTheme`, `WashUpQuotes`, and `Main` launcher | `src/Main.java`, `MainWindow.java`, `ClaimPaymentDialog.java`, `SummaryReportDialog.java`, `WashUpTheme.java`, `WashUpQuotes.java` |
| Dec 6 | John Rey Cabal | Built `OrderDialog`, `ActivityLogDialog`, `ConsoleTests` (56 PASS checks), `README.md`, and screenshot verification | `OrderDialog.java`, `ActivityLogDialog.java`, `test/ConsoleTests.java`, `README.md`, `screenshots/*.png` |
| Dec 6 | Everyone | Cross-package code review, `javac -Xlint:all -Werror` and `javadoc` audit, and fresh-unzip verification | All packages |
| Dec 13 | All Members | Recorded 10-minute demo and codebase walkthrough video, uploaded to YouTube, and verified submission package | `README.md`, `CS214_FinalProject_CleanCommit.zip` |

## Credits and Sources

- Oracle. *The Java Tutorials (Basic I/O, Exceptions, Creating a GUI with Swing)* - used for `BufferedReader`, `BufferedWriter`, `SwingUtilities`, `JTable`, and `TableRowSorter`.
- CS 214 Course Lessons (Encapsulation, Inheritance & Polymorphism, Abstraction & Interfaces, File Handling, Exception Handling, Desktop GUI with Swing, UML & SRS).
- Antigravity AI coding assistant - used for project scaffolding, `WashUpTheme` Swing styling assistance, `ConsoleTests` test case generation, and SVG/SRS formatting; all code was reviewed, compiled, and verified by the team.

## Statement of Originality

We confirm that this project is our own work, that all sources are credited above, and that all data in the program is fake.

| Member | Signature (typed name) | Date |
| :--- | :--- | :--- |
| John Carl Arcenal | John Carl Arcenal | Dec 6, 2026 |
| Ivan Isaac Laganzon | Ivan Isaac Laganzon | Dec 6, 2026 |
| Maynard Josh Manaog | Maynard Josh Manaog | Dec 6, 2026 |
| John Rey Cabal | John Rey Cabal | Dec 6, 2026 |
