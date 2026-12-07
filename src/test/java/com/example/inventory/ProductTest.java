package com.example.inventory;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProductTest {

    @Test
    void shouldCreateProductWithName() {
        Product product = new Product("Coffee");

        assertThat(product.getName()).isEqualTo("Coffee");
    }

    @Test
    void shouldUpdateProductName() {
        Product product = new Product("Coffee");

        product.setName("Milk");

        assertThat(product.getName()).isEqualTo("Milk");
    }

    @Test
    void shouldHaveNullIdBeforePersistence() {
        Product product = new Product("Coffee");

        assertThat(product.getId()).isNull();
    }

    @Test
    void shouldSupportDefaultConstructor() {
        Product product = new Product();

        assertThat(product.getId()).isNull();
        assertThat(product.getName()).isNull();
    }
}
