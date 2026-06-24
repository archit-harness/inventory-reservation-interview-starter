package com.architharness.inventoryreservation.product;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void createsAndReadsProduct() throws Exception {
        MvcResult createResult = createProduct("""
                {
                  "sku": "SKU-001",
                  "name": "Mechanical Keyboard",
                  "description": "Tenkeyless keyboard",
                  "onHandQuantity": 12
                }
                """)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/products/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.sku").value("SKU-001"))
                .andExpect(jsonPath("$.name").value("Mechanical Keyboard"))
                .andExpect(jsonPath("$.description").value("Tenkeyless keyboard"))
                .andExpect(jsonPath("$.onHandQuantity").value(12))
                .andReturn();

        Long id = JsonTestSupport.extractId(createResult);

        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-001"))
                .andExpect(jsonPath("$.onHandQuantity").value(12));
    }

    @Test
    void listsProducts() throws Exception {
        createProduct("""
                {"sku": "SKU-001", "name": "Keyboard", "onHandQuantity": 12}
                """)
                .andExpect(status().isCreated());
        createProduct("""
                {"sku": "SKU-002", "name": "Mouse", "onHandQuantity": 20}
                """)
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void updatesProduct() throws Exception {
        Long id = JsonTestSupport.extractId(createProduct("""
                {"sku": "SKU-001", "name": "Keyboard", "onHandQuantity": 12}
                """)
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(put("/api/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "SKU-001-UPDATED",
                                  "name": "Wireless Keyboard",
                                  "description": "Bluetooth keyboard",
                                  "onHandQuantity": 9
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-001-UPDATED"))
                .andExpect(jsonPath("$.name").value("Wireless Keyboard"))
                .andExpect(jsonPath("$.onHandQuantity").value(9));
    }

    @Test
    void deletesProduct() throws Exception {
        Long id = JsonTestSupport.extractId(createProduct("""
                {"sku": "SKU-001", "name": "Keyboard", "onHandQuantity": 12}
                """)
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(delete("/api/products/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product %d was not found".formatted(id)));
    }

    @Test
    void reportsAvailabilityFromOnHandQuantity() throws Exception {
        Long id = JsonTestSupport.extractId(createProduct("""
                {"sku": "SKU-001", "name": "Keyboard", "onHandQuantity": 12}
                """)
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(get("/api/products/{id}/availability", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(id))
                .andExpect(jsonPath("$.sku").value("SKU-001"))
                .andExpect(jsonPath("$.onHandQuantity").value(12))
                .andExpect(jsonPath("$.availableQuantity").value(12));
    }

    @Test
    void rejectsDuplicateSku() throws Exception {
        createProduct("""
                {"sku": "SKU-001", "name": "Keyboard", "onHandQuantity": 12}
                """)
                .andExpect(status().isCreated());

        createProduct("""
                {"sku": "SKU-001", "name": "Another Keyboard", "onHandQuantity": 3}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Product sku 'SKU-001' already exists"));
    }

    @Test
    void validatesCreateRequest() throws Exception {
        createProduct("""
                {"sku": " ", "name": "", "onHandQuantity": -1}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors.sku").value("sku is required"))
                .andExpect(jsonPath("$.fieldErrors.name").value("name is required"))
                .andExpect(jsonPath("$.fieldErrors.onHandQuantity").value("onHandQuantity must be zero or greater"));
    }

    private org.springframework.test.web.servlet.ResultActions createProduct(String json) throws Exception {
        return mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
