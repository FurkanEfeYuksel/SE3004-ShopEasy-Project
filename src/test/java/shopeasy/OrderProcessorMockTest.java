package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Task 5 – Mocks &amp; Stubs (Chapter 6)
 *
 * <p>Target class: {@link OrderProcessor}
 *
 * <p>Use Mockito to mock {@link InventoryService} and {@link PaymentGateway},
 * then test {@link OrderProcessor#process(String, ShoppingCart)} in isolation.
 *
 * <h3>Required scenarios (at least 4)</h3>
 * <ol>
 *   <li><b>Happy path</b> — inventory available, payment succeeds → non-null {@link Order} returned.</li>
 *   <li><b>Inventory failure</b> — {@code isAvailable()} returns {@code false} for at least one item
 *       → method returns {@code null} AND {@code charge()} is <em>never</em> called.</li>
 *   <li><b>Payment failure</b> — inventory OK, {@code charge()} returns {@code false}
 *       → method returns {@code null}.</li>
 *   <li><b>Partial quantity</b> — define the expected behaviour when only some items
 *       pass the inventory check, and write a test for it.</li>
 * </ol>
 *
 * <h3>Verification</h3>
 * Use {@code verify(paymentGateway, never()).charge(...)} to assert that
 * payment is never attempted when inventory is insufficient.
 *
 * <h3>Reflection (add to your report)</h3>
 * Answer: What does mocking allow you to test that you could not test otherwise?
 * What does it prevent you from testing? When is mocking a bad idea?
 */
@ExtendWith(MockitoExtension.class)
class OrderProcessorMockTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderProcessor orderProcessor;

    private ShoppingCart cart;
    private Product widget;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();
        widget = new Product("P001", "Widget", 25.0, 100);
    }

    // -----------------------------------------------------------------------
    // TODO: Write your mock-based tests below.

    //Scenario 1: Happy Path , meaning:Inventory is available and payment succeeds
    @Test
    void process_InventoryOkAndPaymentOk_ReturnsOrder() {
        cart.addItem(widget, 2); // Total = 50.0 TL


        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 50.0)).thenReturn(true);

        Order order = orderProcessor.process("customer-1", cart);


        assertThat(order).isNotNull();
        assertThat(order.getCustomerId()).isEqualTo("customer-1");
        assertThat(order.getTotal()).isEqualTo(50.0);

        verify(inventoryService).isAvailable(widget, 2);
        verify(paymentGateway).charge("customer-1", 50.0);
    }

    //Scenario 2= Inventory Failure that means isAvailable() returns false and charge() never was called

    @Test
    void process_InventoryFails_ReturnsNullAndNeverAttemptsPayment() {
        cart.addItem(widget, 4);

        when(inventoryService.isAvailable(widget, 4)).thenReturn(false);
        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();

        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    // Scenario 3: Payment Failure :Inventory part has no problem but charge() returns false

    @Test
    void process_PaymentFails_ReturnsNull() {
        cart.addItem(widget, 1); // Total = 25.0 TL

        when(inventoryService.isAvailable(widget, 1)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 25.0)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();
        verify(inventoryService).isAvailable(widget, 1);
        verify(paymentGateway).charge("customer-1", 25.0);
    }

    //Scenario 4: Partial Quantity / Multiple Items
    // in this scenario The cart contains two distinct products. The first product is in stock, but the second product is out of stock

    @Test
    void process_PartialQuantityWithMultipleItems_AbortsOnFirstFailure() {
        Product gadget = new Product("P002", "Gadget", 10.0, 50);
        cart.addItem(widget, 2); // item 1
        cart.addItem(gadget, 5); // item 2

        // First item  available second item is out of stock
        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(inventoryService.isAvailable(gadget, 5)).thenReturn(false);

        Order order = orderProcessor.process("customer-2", cart);

        assertThat(order).isNull();

        verify(inventoryService).isAvailable(widget, 2);
        verify(inventoryService).isAvailable(gadget, 5);
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    //Additional argument validatuon tests=

    @Test
    void process_InvalidInputs_ShouldThrowIllegalArgumentException() {
        // ID can't be null or blank
        assertThatThrownBy(() -> orderProcessor.process("", cart))
                .isInstanceOf(IllegalArgumentException.class);

        //  cant be null
        assertThatThrownBy(() -> orderProcessor.process("customer-1", null))
                .isInstanceOf(IllegalArgumentException.class);

        // can't be emmpty
        ShoppingCart emptyCart = new ShoppingCart();
        assertThatThrownBy(() -> orderProcessor.process("customer-1", emptyCart))
                .isInstanceOf(IllegalArgumentException.class);
    }

    //

}
