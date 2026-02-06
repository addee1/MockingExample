package com.example.shop;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
public class ShoppingCartTest {

    @Test
    void shouldReturnZeroTotalPriceForEmptyCart() {
        ShoppingCart cart = new ShoppingCart();

        assertThat(cart.getTotalPrice()).isEqualTo(0.0);

    }
}
