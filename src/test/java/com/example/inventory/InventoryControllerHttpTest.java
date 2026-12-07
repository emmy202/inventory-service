package com.example.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InventoryControllerHttpTest {

    private ProductRepository repository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepository.class);

        InventoryController controller =
                new InventoryController(repository);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void shouldReturnExistingProducts() throws Exception {

        when(repository.findAll()).thenReturn(
                List.of(
                        new Product("Coffee"),
                        new Product("Milk")
                )
        );

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Coffee"))
                .andExpect(jsonPath("$[1].name").value("Milk"));

        verify(repository).findAll();
    }

    @Test
    void shouldReturnEmptyInventory() throws Exception {

        when(repository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(repository).findAll();
    }

    @Test
    void shouldCreateProduct() throws Exception {

        when(repository.save(any(Product.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Coffee"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Coffee"));

        verify(repository).save(
                argThat(product ->
                        "Coffee".equals(product.getName()))
        );
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectMissingRequestBody() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectUnsupportedHttpMethod() throws Exception {

        mockMvc.perform(delete("/api/products"))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(repository);
    }

    @Test
    void shouldReturnNotFoundForUnknownEndpoint() throws Exception {

        mockMvc.perform(get("/api/unknown"))
                .andExpect(status().isNotFound());

        verifyNoInteractions(repository);
    }
}
