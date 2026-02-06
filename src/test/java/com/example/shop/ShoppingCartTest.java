package com.example.shop;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
public class ShoppingCartTest {

    @Test
    void shouldReturnZeroTotalPriceForEmptyCart() {
        ShoppingCart cart = new ShoppingCart();

        assertThat(cart.getTotalPrice()).isEqualTo(0.0);

    }

    @Test
    void shouldCalculateTotalPriceForSingleItem() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 10.0);

        assertThat(cart.getTotalPrice()).isEqualTo(10.0);
    }

    @Test
    void shouldIncreaseTotalPriceWhenSameItemIsAddedTwice() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 10.0);
        cart.addItem("Apple", 10.0);

        assertThat(cart.getTotalPrice()).isEqualTo(20.0);
    }
    @Test
    void shouldUpdateItemQuantity() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 10.0);
        cart.updateQuantity("Apple", 3);

        assertThat(cart.getTotalPrice()).isEqualTo(30.0);
    }

    @Test
    void shouldRemoveItemFromCart() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 10.0);
        cart.addItem("Banana", 5.0);

        cart.removeItem("Apple");

        assertThat(cart.getTotalPrice()).isEqualTo(5.0);
    }

    @Test
    void shouldDoNothingWhenRemovingNonExistingItem() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 10.0);
        cart.removeItem("Banana"); // finns inte i kundvagnenn

        assertThat(cart.getTotalPrice()).isEqualTo(10.0);
    }

    @Test
    void shouldApplyPercentageDiscountToTotalPrice() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 100.0);
        cart.applyDiscount(0.10); // 10 %

        assertThat(cart.getTotalPrice()).isEqualTo(90.0);
    }

    @Test
    void shouldReturnZeroWhenDiscountAppliedToEmptyCart() {
        ShoppingCart cart = new ShoppingCart();

        cart.applyDiscount(0.10);

        assertThat(cart.getTotalPrice()).isEqualTo(0.0);
    }

    @Test
    void shouldNotAllowNegativeDiscount() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 100.0);
        cart.applyDiscount(-0.10);

        assertThat(cart.getTotalPrice()).isEqualTo(100.0);
    }

    @Test
    void shouldRemoveItemWhenQuantityIsSetToZero() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 10.0);
        cart.updateQuantity("Apple", 0);

        cart.updateQuantity("Apple", 1);

        assertThat(cart.getTotalPrice()).isEqualTo(0.0);
    }

    @Test
    void shouldNotAllowDiscountGreaterThanOne() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 100.0);
        cart.applyDiscount(1.5); // 150 %

        assertThat(cart.getTotalPrice()).isEqualTo(100.0);
    }
    @Test
    void shouldApplyDiscountToTotalOfMultipleItems() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 50.0);
        cart.addItem("Banana", 50.0);
        cart.applyDiscount(0.10); // 10 %

        assertThat(cart.getTotalPrice()).isEqualTo(90.0);
    }


}
