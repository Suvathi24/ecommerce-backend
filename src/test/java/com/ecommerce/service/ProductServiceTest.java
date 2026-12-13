package com.ecommerce.service;

import com.ecommerce.dto.ProductRequestDTO;
import com.ecommerce.dto.ProductResponseDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.CategoryNotFoundException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;


    @Test
    void getAllProductsAsDTO_returnsAllProducts() {

        // Arrange
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Laptop");
        product1.setPrice(50000.0);
        product1.setQuantity(10);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Mobile");
        product2.setPrice(20000.0);
        product2.setQuantity(20);

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2));

        // Act
        List<ProductResponseDTO> result =
                productService.getAllProductsAsDTO();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getName());
        assertEquals("Mobile", result.get(1).getName());

        // Verify
        verify(productRepository).findAll();
    }

    @Test
    void getAllProducts_returnsAllProducts() {

        // Arrange
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Laptop");

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Mobile");

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2));

        // Act
        List<Product> result = productService.getAllProducts();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getName());
        assertEquals("Mobile", result.get(1).getName());

        // Verify
        verify(productRepository).findAll();
    }

    @Test
    void getProductByIdAsDTO_returnsProductWhenFound() {

        // Arrange
        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(50000.0);
        product.setQuantity(10);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        // Act
        ProductResponseDTO result =
                productService.getProductByIdAsDTO(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
        assertEquals(50000.0, result.getPrice());
        assertEquals(10, result.getQuantity());

        // Verify
        verify(productRepository).findById(1L);
    }


    @Test
    void getProductByIdAsDTO_throwsExceptionWhenNotFound() {

        // Arrange
        when(productRepository.findById(100L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProductNotFoundException.class, () -> {
            productService.getProductByIdAsDTO(100L);
        });

        // Verify
        verify(productRepository).findById(100L);

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void createProduct_createsProductSuccessfully() {

        // Arrange
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("Laptop");
        request.setPrice(50000.0);
        request.setQuantity(10);
        request.setCategoryId(1L);

        Product savedProduct = new Product();
        savedProduct.setId(1L);
        savedProduct.setName("Laptop");
        savedProduct.setPrice(50000.0);
        savedProduct.setQuantity(10);
        savedProduct.setCategory(category);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        // Act
        Product result = productService.createProduct(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
        assertEquals(50000.0, result.getPrice());
        assertEquals(10, result.getQuantity());
        assertEquals(category, result.getCategory());

        // Verify
        verify(categoryRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_throwsExceptionWhenCategoryNotFound() {
        // Arrange
        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("Laptop");
        request.setPrice(50000.0);
        request.setQuantity(10);
        request.setCategoryId(100L);

        when(categoryRepository.findById(100L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CategoryNotFoundException.class, () -> {
            productService.createProduct(request);
        });

        // Verify
        verify(categoryRepository).findById(100L);

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void updateProduct_updatesExistingProductSuccessfully() {

        // Arrange
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Old Laptop");
        existingProduct.setPrice(40000.0);
        existingProduct.setQuantity(5);

        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("New Laptop");
        request.setPrice(50000.0);
        request.setQuantity(10);
        request.setCategoryId(1L);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        // Act
        Product result = productService.updateProduct(1L, request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("New Laptop", result.getName());
        assertEquals(50000.0, result.getPrice());
        assertEquals(10, result.getQuantity());
        assertEquals(category, result.getCategory());

        // Verify
        verify(productRepository).findById(1L);
        verify(categoryRepository).findById(1L);
        verify(productRepository).save(existingProduct);
    }

    @Test
    void updateProduct_throwsExceptionWhenProductNotFound() {

        // Arrange
        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("New Laptop");
        request.setPrice(50000.0);
        request.setQuantity(10);
        request.setCategoryId(1L);

        when(productRepository.findById(100L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProductNotFoundException.class, () -> {
            productService.updateProduct(100L, request);
        });

        // Verify
        verify(productRepository).findById(100L);

        verify(categoryRepository, never())
                .findById(anyLong());

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void updateProduct_throwsExceptionWhenCategoryNotFound() {

        // Arrange
        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Old Laptop");
        existingProduct.setPrice(40000.0);
        existingProduct.setQuantity(5);

        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("New Laptop");
        request.setPrice(50000.0);
        request.setQuantity(10);
        request.setCategoryId(100L);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(categoryRepository.findById(100L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CategoryNotFoundException.class, () -> {
            productService.updateProduct(1L, request);
        });

        // Verify
        verify(productRepository).findById(1L);
        verify(categoryRepository).findById(100L);

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void deleteProduct_deletesProductSuccessfully() {

        // Arrange
        Long productId = 1L;

        // Act
        productService.deleteProduct(productId);

        // Assert & Verify
        verify(productRepository).deleteById(1L);
    }

    @Test
    void getProductsAsDTO_returnsPaginatedProducts() {

        // Arrange
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Laptop");
        product1.setPrice(50000.0);
        product1.setQuantity(10);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Mobile");
        product2.setPrice(20000.0);
        product2.setQuantity(20);

        Pageable pageable = PageRequest.of(
                0, 2, Sort.by("id").ascending());

        Page<Product> productPage = new PageImpl<>(
                List.of(product1, product2), pageable, 2);

        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(productPage);

        // Act
        Page<ProductResponseDTO> result =
                productService.getProductsAsDTO(0, 2, "id");

        // Assert
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals("Laptop", result.getContent().get(0).getName());
        assertEquals("Mobile", result.getContent().get(1).getName());

        // Verify
        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    void searchProductsAsDTO_returnsMatchingProducts() {

        // Arrange
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Laptop");
        product1.setPrice(50000.0);
        product1.setQuantity(10);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Gaming Laptop");
        product2.setPrice(70000.0);
        product2.setQuantity(5);

        when(productRepository.findByNameContainingIgnoreCase("Laptop"))
                .thenReturn(List.of(product1, product2));

        // Act
        List<ProductResponseDTO> result =
                productService.searchProductsAsDTO("Laptop");

        // Assert
        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getName());
        assertEquals("Gaming Laptop", result.get(1).getName());

        // Verify
        verify(productRepository)
                .findByNameContainingIgnoreCase("Laptop");
    }

    @Test
    void filterProductsByPriceAsDTO_returnsProductsWithinPriceRange() {

        // Arrange
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Mouse");
        product1.setPrice(500.0);
        product1.setQuantity(10);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Keyboard");
        product2.setPrice(1500.0);
        product2.setQuantity(5);

        when(productRepository.findByPriceBetween(500.0, 2000.0))
                .thenReturn(List.of(product1, product2));

        // Act
        List<ProductResponseDTO> result =
                productService.filterProductsByPriceAsDTO(500.0, 2000.0);

        // Assert
        assertEquals(2, result.size());
        assertEquals("Mouse", result.get(0).getName());
        assertEquals("Keyboard", result.get(1).getName());
        assertEquals(500.0, result.get(0).getPrice());
        assertEquals(1500.0, result.get(1).getPrice());

        // Verify
        verify(productRepository)
                .findByPriceBetween(500.0, 2000.0);
    }

    @Test
    void searchAndFilterProductsAsDTO_returnsFilteredAndPaginatedProducts() {

        // Arrange
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Laptop");
        product1.setPrice(50000.0);
        product1.setQuantity(10);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Gaming Laptop");
        product2.setPrice(70000.0);
        product2.setQuantity(5);

        Pageable pageable = PageRequest.of(
                0, 2, Sort.by("id").ascending());

        Page<Product> productPage = new PageImpl<>(
                List.of(product1, product2), pageable, 2);

        when(productRepository.searchAndFilterProducts(
                "Laptop", 40000.0, 80000.0, pageable))
                .thenReturn(productPage);

        // Act
        Page<ProductResponseDTO> result =
                productService.searchAndFilterProductsAsDTO(
                        "Laptop", 40000.0, 80000.0, 0, 2, "id");

        // Assert
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals("Laptop", result.getContent().get(0).getName());
        assertEquals("Gaming Laptop", result.getContent().get(1).getName());

        // Verify
        verify(productRepository).searchAndFilterProducts(
                eq("Laptop"),
                eq(40000.0),
                eq(80000.0),
                any(Pageable.class));
    }

    @Test
    void getProductsByIdAsDTO_returnsProductsByCategoryId() {

        // Arrange
        Category category = new Category();
        category.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(50000.0);
        product.setQuantity(10);
        product.setCategory(category);

        when(productRepository.findByCategory_Id(1L))
                .thenReturn(List.of(product));

        // Act
        List<ProductResponseDTO> result =
                productService.getProductsByIdAsDTO(1L);

        // Assert
        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        assertEquals(1L, result.get(0).getCategoryId());

        // Verify
        verify(productRepository).findByCategory_Id(1L);
    }
}
