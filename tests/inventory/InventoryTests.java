package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
    private static final int EMPTY_SIZE = 0;
    private static final int ZERO_QUANTITY = 0;
    private static final int TWO_ITEMS = 2;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String MISSING_CODE = "missing";
    private static final String OTHER_NAME = "Other item";
    private static final String SEPARATOR = ": ";
    private static final List<String> EMPTY_STRINGS = List.of();
    private static final List<String> INITIAL_CODES = List.of(WEAPON_CODE, POTION_CODE);
    private static final List<String> REVERSED_CODES = List.of(POTION_CODE, WEAPON_CODE);
    private static final String ATTACK_MESSAGE = "Attack: Sword";
    private static final String DRINK_MESSAGE = "Drink: Potion";
    private static final String EMPTY_MESSAGE = "Empty: Potion";

    private InventoryTests() {
    }

    public static void main(String[] arguments) {
        int failures = 0;
        failures += runTest("empty inventory", InventoryTests::testEmptyInventory);
        failures += runTest("duplicate code", InventoryTests::testDuplicateCode);
        failures += runTest("search by text", InventoryTests::testSearchByText);
        failures += runTest("missing code", InventoryTests::testMissingCode);
        failures += runTest("use order and potion quantity", InventoryTests::testUseOrderAndPotionQuantity);
        failures += runTest("null add and remove", InventoryTests::testNullOperations);
        failures += runTest("same names and case sensitivity", InventoryTests::testSameNamesAndCase);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("snapshot immutability", InventoryTests::testSnapshotImmutability);
        failures += runTest("snapshot independence", InventoryTests::testSnapshotIndependence);
        failures += runTest("clear", InventoryTests::testClear);
        failures += runTest("item validation", InventoryTests::testItemValidation);
        failures += runTest("quantity and base item", InventoryTests::testQuantityAndBaseItem);
        failures += runTest("multiple potion uses", InventoryTests::testMultiplePotionUses);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }

        System.out.println("All inventory tests passed.");
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Initial size");
        expectEqual(EMPTY_STRINGS, inventory.listCodes(), "Initial codes");
        expectEqual(EMPTY_STRINGS, inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testDuplicateCode() {
        Inventory inventory = new Inventory();
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        String duplicateCode = new String(POTION_CODE);
        Item duplicate = new Item(duplicateCode, OTHER_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(original), "First insertion");
        expectEqual(false, inventory.add(duplicate), "Duplicate code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after duplicate");
        expectEqual(Optional.of(original), inventory.findByCode(POTION_CODE), "Original item is kept");
        List<String> expectedCodes = List.of(POTION_CODE);
        expectEqual(expectedCodes, inventory.listCodes(), "Order after duplicate");
    }

    private static void testSearchByText() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);

        String equivalentCode = new String(POTION_CODE);
        expectEqual(Optional.of(potion), inventory.findByCode(equivalentCode), "Search by equal text");
    }

    private static void testMissingCode() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);

        expectEqual(Optional.empty(), inventory.findByCode(MISSING_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        List<String> firstMessages = List.of(ATTACK_MESSAGE, DRINK_MESSAGE);
        List<String> secondMessages = List.of(ATTACK_MESSAGE, EMPTY_MESSAGE);

        expectEqual(firstMessages, inventory.useAll(), "First use");
        expectEqual(secondMessages, inventory.useAll(), "Second use");
        expectEqual(ZERO_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullOperations() {
        Inventory inventory = createTwoItemInventory();

        expectEqual(false, inventory.add(null), "Null insertion");
        expectEqual(false, inventory.removeByCode(null), "Null removal");
        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Remove absent code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size after rejected operations");
        expectEqual(INITIAL_CODES, inventory.listCodes(), "Order after rejected operations");
    }

    private static Inventory createTwoItemInventory() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);
        return inventory;
    }

    private static void testSameNamesAndCase() {
        Inventory inventory = new Inventory();
        String upperCode = "HEALING";
        Item lower = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item upper = new Item(upperCode, POTION_NAME, SINGLE_ITEM);
        List<String> expectedCodes = List.of(POTION_CODE, upperCode);

        expectEqual(true, inventory.add(lower), "Lowercase code insertion");
        expectEqual(true, inventory.add(upper), "Uppercase code with the same name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Same-name items count");
        expectEqual(Optional.of(lower), inventory.findByCode(POTION_CODE), "Lowercase lookup");
        expectEqual(Optional.of(upper), inventory.findByCode(upperCode), "Uppercase lookup");
        expectEqual(expectedCodes, inventory.listCodes(), "Case-sensitive order");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = createTwoItemInventory();
        Item replacement = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        String equivalentCode = new String(WEAPON_CODE);
        List<String> remainingCodes = List.of(POTION_CODE);

        expectEqual(true, inventory.removeByCode(equivalentCode), "Remove by equal text");
        expectEqual(Optional.empty(), inventory.findByCode(WEAPON_CODE), "Removed item absent");
        expectEqual(remainingCodes, inventory.listCodes(), "Remaining order");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after removal");
        expectEqual(false, inventory.removeByCode(WEAPON_CODE), "Second removal");
        expectEqual(true, inventory.add(replacement), "Reinsertion");
        expectEqual(REVERSED_CODES, inventory.listCodes(), "Reinserted item at the end");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size after reinsertion");
        expectEqual(Optional.of(replacement), inventory.findByCode(WEAPON_CODE), "Reinserted object");
    }

    private static void testSnapshotImmutability() {
        Inventory inventory = createTwoItemInventory();
        List<String> snapshot = inventory.listCodes();

        expectThrows(UnsupportedOperationException.class, () -> snapshot.add(MISSING_CODE),
                "Snapshot rejects insertion");
        expectThrows(UnsupportedOperationException.class, () -> snapshot.remove(WEAPON_CODE),
                "Snapshot rejects removal");
        expectEqual(INITIAL_CODES, snapshot, "Snapshot after rejected edits");
        expectEqual(INITIAL_CODES, inventory.listCodes(), "Inventory after rejected snapshot edits");
    }

    private static void testSnapshotIndependence() {
        Inventory inventory = createTwoItemInventory();
        List<String> snapshot = inventory.listCodes();
        String extraCode = "extra";
        Item extra = new Item(extraCode, OTHER_NAME, SINGLE_ITEM);
        List<String> withExtra = List.of(WEAPON_CODE, POTION_CODE, extraCode);
        List<String> withoutWeapon = List.of(POTION_CODE, extraCode);

        expectEqual(true, inventory.add(extra), "Add after snapshot");
        expectEqual(withExtra, inventory.listCodes(), "New snapshot after addition");
        expectEqual(INITIAL_CODES, snapshot, "Old snapshot after addition");
        expectEqual(true, inventory.removeByCode(WEAPON_CODE), "Remove after snapshot");
        expectEqual(withoutWeapon, inventory.listCodes(), "New snapshot after removal");
        expectEqual(INITIAL_CODES, snapshot, "Old snapshot after removal");
        inventory.clear();
        expectEqual(EMPTY_STRINGS, inventory.listCodes(), "New snapshot after clear");
        expectEqual(INITIAL_CODES, snapshot, "Old snapshot after clear");
    }

    private static void testClear() {
        Inventory inventory = createTwoItemInventory();
        inventory.clear();
        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after two clears");
        expectEqual(EMPTY_STRINGS, inventory.listCodes(), "Codes after clear");
        expectEqual(EMPTY_STRINGS, inventory.useAll(), "Use after clear");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Lookup after clear");
    }

    private static void testItemValidation() {
        String emptyText = "";
        String blankCode = " \t ";
        String paddedCode = " healing ";
        Item valid = new Item(paddedCode, emptyText, SINGLE_ITEM);

        expectThrows(IllegalArgumentException.class, () -> new Item(null, POTION_NAME, SINGLE_ITEM),
                "Null item code");
        expectThrows(IllegalArgumentException.class, () -> new Item(emptyText, POTION_NAME, SINGLE_ITEM),
                "Empty item code");
        expectThrows(IllegalArgumentException.class, () -> new Item(blankCode, POTION_NAME, SINGLE_ITEM),
                "Blank item code");
        expectThrows(NullPointerException.class, () -> new Item(POTION_CODE, null, SINGLE_ITEM),
                "Null item name");
        expectEqual(paddedCode, valid.getCode(), "Nonblank code preserved");
        expectEqual(emptyText, valid.getName(), "Empty item name accepted");
    }

    private static void testQuantityAndBaseItem() {
        int negativeQuantity = -3;
        Item item = new Item(POTION_CODE, POTION_NAME, negativeQuantity);
        String expectedMessage = "Item: Potion";

        expectEqual(ZERO_QUANTITY, item.getQuantity(), "Negative initial quantity");
        item.setQuantity(TWO_ITEMS);
        expectEqual(expectedMessage, item.use(), "Base item message");
        expectEqual(TWO_ITEMS, item.getQuantity(), "Base item amount unchanged");
        item.setQuantity(negativeQuantity);
        expectEqual(ZERO_QUANTITY, item.getQuantity(), "Negative assigned quantity");
    }

    private static void testMultiplePotionUses() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, TWO_ITEMS);
        inventory.add(potion);
        List<String> drinkMessages = List.of(DRINK_MESSAGE);
        List<String> emptyMessages = List.of(EMPTY_MESSAGE);

        expectEqual(drinkMessages, inventory.useAll(), "First of two doses");
        expectEqual(SINGLE_ITEM, potion.getQuantity(), "Quantity after first dose");
        expectEqual(drinkMessages, inventory.useAll(), "Last dose");
        expectEqual(ZERO_QUANTITY, potion.getQuantity(), "Quantity after last dose");
        expectEqual(emptyMessages, inventory.useAll(), "Use at zero");
        expectEqual(ZERO_QUANTITY, potion.getQuantity(), "Quantity remains zero");
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return 0;
        } catch (AssertionError | RuntimeException exception) {
            System.err.println("FAIL " + name + SEPARATOR + exception);
            return 1;
        }
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + SEPARATOR + "expected " + expected + ", got " + actual);
        }
    }

    private static void expectThrows(Class<? extends RuntimeException> expected, Runnable action, String context) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception)) {
                return;
            }

            throw new AssertionError(context + SEPARATOR + "unexpected exception " + exception, exception);
        }

        throw new AssertionError(context + SEPARATOR + "exception not thrown");
    }
}
