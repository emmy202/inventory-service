package com.example.inventory;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "spring.datasource.hikari.maximum-pool-size=3"
})
@Testcontainers
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ProductRepositoryIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("inventory_test_db")
                    .withUsername("inventory_test")
                    .withPassword("inventory_test_password")
                    .withCreateContainerCmdModifier(cmd ->
                            cmd.getHostConfig()
                                    .withMemory(256L * 1024 * 1024)
                    );

    @Autowired
    private ProductRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldPersistProduct() {
        Product saved = repository.saveAndFlush(
                new Product("Coffee")
        );

        Long id = saved.getId();

        entityManager.clear();

        Product persisted = repository.findById(id)
                .orElseThrow();

        assertThat(persisted.getName())
                .isEqualTo("Coffee");
    }

    @Test
    void shouldGenerateProductId() {
        Product product = new Product("Milk");

        assertThat(product.getId()).isNull();

        Product saved = repository.saveAndFlush(product);

        assertThat(saved.getId())
                .isNotNull()
                .isPositive();
    }

    @Test
    void shouldFindProductById() {
        Product saved = repository.saveAndFlush(
                new Product("Docker Coffee")
        );

        Long id = saved.getId();

        entityManager.clear();

        assertThat(repository.findById(id))
                .isPresent()
                .hasValueSatisfying(product ->
                        assertThat(product.getName())
                                .isEqualTo("Docker Coffee")
                );
    }

    @Test
    void shouldRetrieveAllProducts() {
        repository.save(new Product("Coffee"));
        repository.save(new Product("Milk"));

        repository.flush();
        entityManager.clear();

        assertThat(repository.findAll())
                .extracting(Product::getName)
                .containsExactlyInAnyOrder("Coffee", "Milk");
    }

    @Test
    void shouldUpdateProduct() {
        Product saved = repository.saveAndFlush(
                new Product("Coffee")
        );

        Long id = saved.getId();

        entityManager.clear();

        Product existing = repository.findById(id)
                .orElseThrow();

        existing.setName("Updated Coffee");

        repository.saveAndFlush(existing);

        entityManager.clear();

        Product updated = repository.findById(id)
                .orElseThrow();

        assertThat(updated.getName())
                .isEqualTo("Updated Coffee");
    }

    @Test
    void shouldDeleteProduct() {
        Product saved = repository.saveAndFlush(
                new Product("Coffee")
        );

        Long id = saved.getId();

        repository.deleteById(id);

        repository.flush();
        entityManager.clear();

        assertThat(repository.findById(id))
                .isEmpty();
    }
}
