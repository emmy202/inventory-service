package com.example.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class InventoryControllerTest {

    private ProductRepository repository;
    private InventoryController controller;

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepository.class);
        controller = new InventoryController(repository);
    }

    @Test
    void shouldReturnExistingProducts() {
        List<Product> products = List.of(
            new Product("Coffee"),
            new Product("Milk")
        );

        when(repository.findAll()).thenReturn(products);

        List<Product> result = controller.getProducts();

        assertThat(result).containsExactlyElementsOf(products);

        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldReturnEmptyInventory() {
        when(repository.findAll()).thenReturn(List.of());

        List<Product> result = controller.getProducts();

        assertThat(result).isEmpty();

        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldSaveAndReturnProduct() {
        Product input = new Product("Coffee");
        Product saved = new Product("Coffee");

        when(repository.save(input)).thenReturn(saved);

        Product result = controller.createProduct(input);

        assertThat(result).isSameAs(saved);
        assertThat(result.getName()).isEqualTo("Coffee");

        verify(repository).save(input);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldPropagateRepositoryReadFailure() {
        RuntimeException failure =
            new RuntimeException("Database unavailable");

        when(repository.findAll()).thenThrow(failure);

        assertThatThrownBy(controller::getProducts)
            .isSameAs(failure);

        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldPropagateRepositoryWriteFailure() {
        Product product = new Product("Coffee");

        RuntimeException failure =
            new RuntimeException("Unable to save product");

        when(repository.save(product)).thenThrow(failure);

        assertThatThrownBy(() -> controller.createProduct(product))
            .isSameAs(failure);

        verify(repository).save(product);
        verifyNoMoreInteractions(repository);
    }
}
