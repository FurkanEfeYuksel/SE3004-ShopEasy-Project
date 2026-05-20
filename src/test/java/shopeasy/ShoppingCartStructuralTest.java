package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 2 – Structural Testing &amp; Code Coverage (Chapter 3)
 *
 * <p>Target class: {@link ShoppingCart}
 *
 * <h3>Workflow</h3>
 * <ol>
 *   <li>Write an initial test suite based on the specification (Javadoc of ShoppingCart).</li>
 *   <li>Run {@code mvn test} to generate the JaCoCo report:
 *       <pre>  target/site/jacoco/index.html</pre></li>
 *   <li>Open the report, navigate to {@code ShoppingCart}, and identify uncovered branches.</li>
 *   <li>Add tests specifically to cover those branches until branch coverage &gt;= 80%.</li>
 *   <li>Take a screenshot of the final JaCoCo summary and put it in {@code report/jacoco-screenshot.png}.</li>
 * </ol>
 *
 * <h3>Branches to think about</h3>
 * <ul>
 *   <li>{@code addItem}: product already in cart vs. new product</li>
 *   <li>{@code removeItem}: product found vs. not found in cart</li>
 *   <li>{@code updateQuantity}: product found vs. not found, quantity valid vs. invalid</li>
 *   <li>{@code applyDiscount}: zero discount, positive discount</li>
 *   <li>{@code total}: empty cart vs. non-empty cart</li>
 * </ul>
 *
 * <h3>Bonus (PIT Mutation Testing)</h3>
 * Run: {@code mvn org.pitest:pitest-maven:mutationCoverage}
 * <br>Examine the HTML report in {@code target/pit-reports/}. Find two surviving mutants,
 * explain why each survived, and describe a test that would kill it. Add this analysis
 * to your reflection report.
 */
class ShoppingCartStructuralTest {

    private ShoppingCart cart;
    private Product apple;
    private Product banana;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();
        apple  = new Product("P001", "Apple",  1.50, 100);
        banana = new Product("P002", "Banana", 0.80, 50);
    }

    // -----------------------------------------------------------------------
    // TODO: Write your tests below.
    //

// === 1. addItem Branches ===

    /**
     * Branch: addItem - new product
     * Loop finishes without finding the product id, then adds a new CartItem line.
     */
    @Test
    void testAddItem_NewProduct_ShouldCreateNewCartLine() {
        cart.addItem(apple, 5);

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(7.50); // 5 * 1.50
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
    }

    @Test
    void testAddItem_ProductAlreadyInCart_ShouldCombineQuantities() {
        cart.addItem(apple, 5);
        cart.addItem(apple, 3); // Adding the same product again

        assertThat(cart.itemCount()).isEqualTo(1); // Should still be 1 distinct line
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(8); // 5 + 3
        assertThat(cart.total()).isEqualTo(12.00); // 8 * 1.50
    }

//removeItem Branches:   Branch: removeItem - product found vs. not found in cart
    @Test
    void testRemoveItem_ProductFoundAndNotFound_ShouldBehaveCorrectly() {
        cart.addItem(apple, 2);
        cart.addItem(banana, 5);

        // Try to remove a non-existent product ID (should do nothing, no branches fail)
        cart.removeItem("NON_EXISTENT");
        assertThat(cart.itemCount()).isEqualTo(2);

        // Remove a product that exists
        cart.removeItem("P001"); // Removes apple
        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.getItems().get(0).getProduct().getId()).isEqualTo("P002"); // Banana remains
    }
//updateQuantity Branches:   Branch: updateQuantity - quantity invalid (quantity <= 0)
    @Test
    void testUpdateQuantity_InvalidQuantity_ShouldThrowIllegalArgumentException() {
        cart.addItem(apple, 2);

        assertThatThrownBy(() -> cart.updateQuantity("P001", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be > 0");

        assertThatThrownBy(() -> cart.updateQuantity("P001", -3))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testUpdateQuantity_ProductFound_ShouldModifyQuantity() {
        cart.addItem(apple, 2);

        cart.updateQuantity("P001", 10);

        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(10);
        assertThat(cart.total()).isEqualTo(15.00); // 10 * 1.50
    }

    @Test
    void testUpdateQuantity_ProductNotFound_ShouldThrowIllegalArgumentException() {
        cart.addItem(apple, 2);

        assertThatThrownBy(() -> cart.updateQuantity("P002", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found in cart: P002");
    }

//applyDiscount Branches:   Branch: applyDiscount - zero discount vs. positive discount
    @Test
    void testApplyDiscount_ZeroAndPositiveDiscountRates() {
        cart.addItem(apple, 10); // Total: 15.00

        // Zero discount branch
        double zeroDiscountTotal = cart.applyDiscount(0);
        assertThat(zeroDiscountTotal).isEqualTo(15.00);

        // Positive discount branch
        double positiveDiscountTotal = cart.applyDiscount(20);
        assertThat(positiveDiscountTotal).isEqualTo(12.00); // 15.00 - 3.00

        // Subtotal (cart.total()) should remain unchanged after calls
        assertThat(cart.total()).isEqualTo(15.00);
    }
// Total Branches;   Branch: total - empty cart vs. non-empty cart
    @Test
    void testTotal_EmptyCartVsNonEmptyCart() {
        // Empty cart branch
        assertThat(cart.total()).isEqualTo(0.0);
        assertThat(cart.itemCount()).isEqualTo(0);

        // Non-empty cart branch
        cart.addItem(apple, 2);  // 3.00
        cart.addItem(banana, 5); // 4.00
        assertThat(cart.total()).isEqualTo(7.00);
    }

//Other Helper Methods;
    @Test
    void testClear_ShouldRemoveAllEntriesFromCart() {
        cart.addItem(apple, 1);
        cart.addItem(banana, 2);
        assertThat(cart.itemCount()).isEqualTo(2);

        cart.clear();

        assertThat(cart.itemCount()).isEqualTo(0);
        assertThat(cart.total()).isEqualTo(0.0);
    }

    @Test
    void testGetItems_ShouldReturnUnmodifiableView() {
        cart.addItem(apple, 1);

        // Modifying the list directly through getItems() should throw UnsupportedOperationException
        assertThatThrownBy(() -> cart.getItems().add(new CartItem(banana, 1)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void testToString_ShouldReturnFormattedString() {
        cart.addItem(apple, 2); // 3.00 TL

        String decimalSeparator = String.format("%.2f", 3.0).contains(",") ? "," : ".";
        String expected = "ShoppingCart{items=1, total=3" + decimalSeparator + "00}";

        assertThat(cart.toString()).isEqualTo(expected);
    }
    // Start with happy-path tests, then add tests that target specific branches.
    //
    // HINT: Run `mvn test` after every few tests to see coverage progress.
    // -----------------------------------------------------------------------

}
