package com.ecommerce.controller;

import com.ecommerce.dto.ProductRequestDTO;
import com.ecommerce.dto.ProductResponseDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.service.JwtService;
import com.ecommerce.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void getAllProduct_shouldReturnsOk() throws Exception {
        when(productService.getAllProducts()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk());

        verify(productService).getAllProductsAsDTO();
    }


    @Test
    void getProductById_shouldReturnProduct() throws Exception {

        // Arrange
        ProductResponseDTO response = new ProductResponseDTO();
        response.setId(1L);
        response.setName("Laptop");
        response.setPrice(50000.0);
        response.setQuantity(10);
        response.setCategoryId(1L);

        when(productService.getProductByIdAsDTO(1L))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(50000.0))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.categoryId").value(1));

        // Verify
        verify(productService).getProductByIdAsDTO(1L);
    }


    @Test
    void createProduct_shouldReturnCreatedProduct() throws Exception {

        // Arrange
        Product product = new Product();

        when(productService.createProduct(any(ProductRequestDTO.class)))
                .thenReturn(product);

        ProductResponseDTO response = new ProductResponseDTO();
        response.setId(1L);
        response.setName("Laptop");
        response.setPrice(50000.0);
        response.setQuantity(10);
        response.setCategoryId(1L);

        when(productService.convertToResponseDTO(product))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Laptop",
                                "price": 50000.0,
                                "quantity": 10,
                                "categoryId": 1
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(50000.0))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.categoryId").value(1));

        // Verify
        verify(productService).createProduct(any(ProductRequestDTO.class));
        verify(productService).convertToResponseDTO(product);
    }


    @Test
    void deleteProduct_shouldReturnOk() throws Exception {

        // Act & Assert
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());

        // Verify
        verify(productService).deleteProduct(1L);
    }

}
