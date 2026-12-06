import exceptions.DuplicateOrderIdException;
import exceptions.InvalidOrderDataException;
import exceptions.InvalidStatusTransitionException;
import exceptions.LaundryException;
import exceptions.OrderAlreadyClaimedException;
import exceptions.OrderNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.ComforterOrder;
import model.DryCleanOrder;
import model.LaundryOrder;
import model.OrderFactory;
import model.OrderStatus;
import model.Payable;
import model.Validator;
import model.WashDryFoldOrder;
import service.LaundryService;
import storage.ActivityLog;
import storage.FileOrderStore;
import storage.MemoryOrderStore;
import storage.OrderStore;

/**
 * Zero-dependency console test runner verifying WashUp's model, exceptions,
 * file persistence, damaged-line recovery, and service workflows.
 */
public class ConsoleTests {

    private static int passed = 0;
    private static int failed = 0;

    /**
     * Entry point for running all automated backend checks.
     *
     * @param args unused CLI arguments
     */
    public static void main(String[] args) {
        System.out.println("=== WashUp ConsoleTests (JDK 21) ===");

        testValidatorAndEncapsulation();
        testInheritanceAndPolymorphism();
        testOverloadedPayAndStatusLifecycle();
        testCustomExceptions();
        testFilePersistenceAndMissingStartup();
        testDamagedCsvRecoveryAndBackup();
        testServiceWorkflowAndEditRollback();
        testThousandRecordSearchPerformance();

        System.out.println("------------------------------------");
        System.out.println("Total checks: " + (passed + failed) + " | PASS: " + passed + " | FAIL: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void checkEquals(String name, double expected, double actual) {
        boolean ok = Math.abs(expected - actual) < 0.001;
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void checkThrows(String name, Class<? extends Throwable> expectedType, ThrowingAction action) {
        try {
            action.run();
            failed++;
            System.out.println("[FAIL] " + name + " (no exception thrown)");
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                passed++;
                System.out.println("[PASS] " + name);
            } else {
                failed++;
                System.out.println("[FAIL] " + name + " (expected " + expectedType.getSimpleName()
                        + ", got " + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ")");
            }
        }
    }

    private static void testValidatorAndEncapsulation() {
        try {
            check("Valid Order ID accepted", "WDF-001".equals(Validator.requireOrderId(" WDF-001 ")));
            check("Valid name accepted", "Marco Santos".equals(Validator.requireName(" Marco Santos ")));
            check("Valid size tier normalized", "QUEEN".equals(Validator.requireSizeTier("queen")));
        } catch (InvalidOrderDataException ex) {
            failed++;
            System.out.println("[FAIL] Valid inputs threw unexpectedly: " + ex.getMessage());
        }

        checkThrows("Blank Order ID rejected", InvalidOrderDataException.class, () -> Validator.requireOrderId("  "));
        checkThrows("Bad Order ID pattern rejected", InvalidOrderDataException.class, () -> Validator.requireOrderId("wdf-1"));
        checkThrows("Blank customer name rejected", InvalidOrderDataException.class, () -> Validator.requireName(""));
        checkThrows("Comma in customer name rejected", InvalidOrderDataException.class, () -> Validator.requireName("Santos, Marco"));
        checkThrows("Weight below 0.5 kg rejected", InvalidOrderDataException.class, () -> Validator.requireWeight(0.2));
        checkThrows("Weight non-numeric rejected", InvalidOrderDataException.class, () -> Validator.parseWeight("five"));
        checkThrows("Garments <= 0 rejected", InvalidOrderDataException.class, () -> Validator.requireGarments(0));
        checkThrows("Garments decimal rejected", InvalidOrderDataException.class, () -> Validator.parseGarments("2.5"));
        checkThrows("Unknown comforter tier rejected", InvalidOrderDataException.class, () -> Validator.requireSizeTier("TWIN"));
        checkThrows("Discount > 50% rejected", InvalidOrderDataException.class, () -> Validator.requireDiscountPercent(60.0));
        checkThrows("Bad date rejected", InvalidOrderDataException.class, () -> Validator.requireDate("12/06/2026"));
    }

    private static void testInheritanceAndPolymorphism() {
        try {
            LaundryOrder wdfMin = new WashDryFoldOrder("WDF-101", "Ana Cruz", 2.0, LocalDate.of(2026, 12, 1));
            LaundryOrder wdfRegular = new WashDryFoldOrder("WDF-102", "Ben Lim", 5.5);
            LaundryOrder dcn = new DryCleanOrder("DCN-101", "Carl Tan", 2);
            LaundryOrder cmf = new ComforterOrder("CMF-101", "Dina Ong", "KING");

            check("WashDryFoldOrder is LaundryOrder", wdfMin instanceof LaundryOrder);
            check("DryCleanOrder implements Payable", dcn instanceof Payable);
            checkEquals("WDF minimum 3kg floor (2kg -> PHP 105)", 105.0, wdfMin.computeTotal());
            checkEquals("WDF 5.5kg -> PHP 192.50", 192.50, wdfRegular.computeTotal());
            checkEquals("DCN 2 garments -> PHP 270.00", 270.0, dcn.computeTotal());
            checkEquals("CMF KING -> PHP 300.00", 300.0, cmf.computeTotal());

            List<LaundryOrder> mixed = new ArrayList<>();
            mixed.add(wdfMin);
            mixed.add(wdfRegular);
            mixed.add(dcn);
            mixed.add(cmf);
            double polySum = 0.0;
            for (LaundryOrder order : mixed) {
                polySum += order.computeTotal();
            }
            checkEquals("Polymorphic loop total across 4 orders", 867.50, polySum);

            check("Comparable sorts higher value first (CMF 300 < DCN 270)", cmf.compareTo(dcn) < 0);
        } catch (LaundryException ex) {
            failed++;
            System.out.println("[FAIL] testInheritanceAndPolymorphism threw: " + ex.getMessage());
        }
    }

    private static void testOverloadedPayAndStatusLifecycle() {
        try {
            LaundryOrder o1 = OrderFactory.create("WDF", "WDF-201", "Lia Gomez", "4.0");
            check("New order starts RECEIVED", o1.getStatus() == OrderStatus.RECEIVED);
            o1.markReady();
            check("markReady sets READY", o1.getStatus() == OrderStatus.READY);
            o1.markPaid();
            check("Overloaded markPaid() sets 0% discount", o1.isPaid() && Math.abs(o1.getAmountPaid() - 140.0) < 0.001);
            o1.markClaimed();
            check("markClaimed sets CLAIMED", o1.getStatus() == OrderStatus.CLAIMED);

            LaundryOrder o2 = OrderFactory.create("Comforter", "CMF-201", "Noel Ramos", "QUEEN");
            o2.markReady();
            o2.markPaid(10.0);
            checkEquals("Overloaded markPaid(10%) sets PHP 216.00", 216.0, o2.getAmountPaid());
            o2.markClaimed();
            check("o2 claimed cleanly", o2.getStatus() == OrderStatus.CLAIMED);
        } catch (LaundryException ex) {
            failed++;
            System.out.println("[FAIL] testOverloadedPayAndStatusLifecycle threw: " + ex.getMessage());
        }
    }

    private static void testCustomExceptions() {
        try {
            OrderStore store = new MemoryOrderStore();
            LaundryOrder o1 = OrderFactory.create("DCN", "DCN-301", "Rico Vega", "1");
            store.add(o1);

            checkThrows("DuplicateOrderIdException on duplicate add", DuplicateOrderIdException.class,
                    () -> store.add(OrderFactory.create("DCN", "DCN-301", "Other Name", "2")));

            checkThrows("OrderNotFoundException on missing ID", OrderNotFoundException.class,
                    () -> store.findById("WDF-999"));

            checkThrows("InvalidStatusTransitionException when claiming RECEIVED order",
                    InvalidStatusTransitionException.class,
                    o1::markClaimed);

            o1.markReady();
            checkThrows("InvalidStatusTransitionException when marking READY order ready again",
                    InvalidStatusTransitionException.class,
                    o1::markReady);

            o1.markPaid(20.0);
            o1.markClaimed();
            checkThrows("OrderAlreadyClaimedException on setCustomerName after claim",
                    OrderAlreadyClaimedException.class,
                    () -> o1.setCustomerName("Changed Name"));
        } catch (LaundryException ex) {
            failed++;
            System.out.println("[FAIL] testCustomExceptions setup failed: " + ex.getMessage());
        }
    }

    private static void testFilePersistenceAndMissingStartup() {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("washup_test_persist_");
            Path csvPath = tempDir.resolve("orders.csv");

            FileOrderStore storeMissing = new FileOrderStore(csvPath);
            check("Missing orders.csv starts empty without crash", storeMissing.findAll().isEmpty());
            check("Missing orders.csv reports 0 warnings", storeMissing.getLoadWarnings().isEmpty());

            LaundryOrder wdf = OrderFactory.create("WDF", "WDF-401", "Gina Flores", "4.0");
            LaundryOrder cmf = OrderFactory.create("CMF", "CMF-401", "Jun Mercado", "SINGLE");
            storeMissing.add(wdf);
            storeMissing.add(cmf);

            FileOrderStore reloaded = new FileOrderStore(csvPath);
            check("Reloaded store contains 2 orders", reloaded.findAll().size() == 2);
            checkEquals("Reloaded WDF-401 keeps exact total", 140.0, reloaded.findById("WDF-401").computeTotal());
            check("Reloaded CMF-401 keeps spec", "Single size".equals(reloaded.findById("CMF-401").specSummary()));
        } catch (Exception ex) {
            failed++;
            System.out.println("[FAIL] testFilePersistenceAndMissingStartup threw: " + ex.getMessage());
        } finally {
            deleteDirQuietly(tempDir);
        }
    }

    private static void testDamagedCsvRecoveryAndBackup() {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("washup_test_damaged_");
            Path damagedSample = Path.of("data", "orders_damaged_sample.csv");
            Path testCsv = tempDir.resolve("orders_damaged.csv");
            Files.copy(damagedSample, testCsv);

            FileOrderStore store = new FileOrderStore(testCsv);
            check("Damaged sample loads 1 valid order without crashing", store.findAll().size() == 1);
            check("Damaged sample reports 5 skipped line warnings", store.getLoadWarnings().size() == 5);

            Path backupPath = tempDir.resolve("backup_export.csv");
            store.exportBackup(backupPath);
            check("Backup CSV created with 1 valid line", Files.exists(backupPath)
                    && Files.readAllLines(backupPath, StandardCharsets.UTF_8).size() == 1);
        } catch (Exception ex) {
            failed++;
            System.out.println("[FAIL] testDamagedCsvRecoveryAndBackup threw: " + ex.getMessage());
        } finally {
            deleteDirQuietly(tempDir);
        }
    }

    private static void testServiceWorkflowAndEditRollback() {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("washup_test_service_");
            OrderStore store = new FileOrderStore(tempDir.resolve("orders.csv"));
            ActivityLog log = new ActivityLog(tempDir.resolve("activity_log.csv"));
            LaundryService service = new LaundryService(store, log);

            service.createOrder("WDF", "WDF-501", "Mina Dizon", "5.0");
            service.createOrder("DCN", "DCN-501", "Alex Castillo", "2");
            service.createOrder("CMF", "CMF-501", "Rosa Torres", "KING");

            checkThrows("Invalid edit rolls back customer name cleanly", InvalidOrderDataException.class,
                    () -> service.updateOrder("WDF-501", "Temp Name", "bad_weight"));
            check("Rollback preserved original customer name",
                    "Mina Dizon".equals(service.findById("WDF-501").getCustomerName()));

            service.updateOrder("WDF-501", "Mina Dizon-Cruz", "6.0");
            checkEquals("Updated WDF-501 recomputed to PHP 210.00", 210.0, service.findById("WDF-501").computeTotal());

            checkThrows("Cannot claim RECEIVED order before READY", InvalidStatusTransitionException.class,
                    () -> service.claimOrder("WDF-501", 10.0));

            service.markReady("WDF-501");
            service.claimOrder("WDF-501", 10.0);
            checkEquals("Claimed WDF-501 with 10% discount = PHP 189.00", 189.0, service.findById("WDF-501").computeTotal());

            checkThrows("Cannot edit CLAIMED order", OrderAlreadyClaimedException.class,
                    () -> service.updateOrder("WDF-501", "Anyone", "4.0"));

            checkEquals("Collected revenue = PHP 189.00", 189.0, service.totalCollectedRevenue());
            checkEquals("Pending balance (DCN 270 + CMF 300) = PHP 570.00", 570.0, service.totalPendingBalance());
            checkEquals("Expected total revenue = PHP 759.00", 759.0, service.totalExpectedRevenue());

            Map<String, double[]> summary = service.buildCategorySummary();
            check("Category summary has all 3 categories", summary.size() == 3);
            checkEquals("Dry Clean summary total = PHP 270.00", 270.0, summary.get("Dry Clean")[1]);

            List<LaundryOrder> top2 = service.topOrders(2);
            check("topOrders(2) returns CMF-501 (300) first and DCN-501 (270) second",
                    top2.size() == 2 && "CMF-501".equals(top2.get(0).getOrderId()) && "DCN-501".equals(top2.get(1).getOrderId()));

            service.deleteOrder("DCN-501");
            check("Delete removed DCN-501 leaving 2 active orders", service.findAll().size() == 2);
            check("Activity log recorded all 7 events", service.getActivityHistory().size() == 7);
        } catch (Exception ex) {
            failed++;
            System.out.println("[FAIL] testServiceWorkflowAndEditRollback threw: " + ex.getMessage());
        } finally {
            deleteDirQuietly(tempDir);
        }
    }

    private static void testThousandRecordSearchPerformance() {
        try {
            OrderStore mem = new MemoryOrderStore();
            for (int i = 0; i < 1000; i++) {
                String uniquePrefix = String.format("%c%c%c", 'A' + (i / 100), 'A' + ((i / 10) % 10), 'A' + (i % 10));
                String orderId = String.format("%s-%03d", uniquePrefix, i % 1000);
                LaundryOrder o = switch (i % 3) {
                    case 0 -> new WashDryFoldOrder(orderId, "Customer " + i, 4.0);
                    case 1 -> new DryCleanOrder(orderId, "Customer " + i, 2);
                    default -> new ComforterOrder(orderId, "Customer " + i, "QUEEN");
                };
                mem.add(o);
            }
            long startNs = System.nanoTime();
            List<LaundryOrder> hits = mem.search("Customer 999", null);
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            check("1,000-record search returns exact match in < 2000 ms (" + elapsedMs + " ms)",
                    hits.size() == 1 && elapsedMs < 2000L);
        } catch (Exception ex) {
            failed++;
            System.out.println("[FAIL] testThousandRecordSearchPerformance threw: " + ex.getMessage());
        }
    }

    private static void deleteDirQuietly(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (var stream = Files.walk(dir)) {
            stream.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                    // Best-effort cleanup.
                }
            });
        } catch (IOException ignored) {
            // Best-effort cleanup.
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Throwable;
    }
}
