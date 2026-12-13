package com.ecommerce.controller;

import com.ecommerce.dto.ProductRequestDTO;
import com.ecommerce.dto.ProductResponseDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService=productService;
    }

//    @PostMapping
//    public Product createProduct(@Valid @RequestBody Product product) {
//        return productService.saveProduct(product);
//    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new product",
            description = "Creates a new product. Only ADMIN users can access this API."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO request) {
        Product product=productService.createProduct(request);
        ProductResponseDTO response = productService.convertToResponseDTO(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

//    @GetMapping
//    public List<Product> getAllProducts() {
//        return productService.getAllProducts();
//    }
    @GetMapping
    @Operation(
            summary = "Get all products",
            description = "Fetches all products available in the e-commerce application"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public List<ProductResponseDTO> getAllProducts() {
        return productService.getAllProductsAsDTO();
    }

    @GetMapping("/page")
    @Operation(
            summary = "Get products with pagination",
            description = "Fetches products page by page with configurable page size and sorting"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public Page<ProductResponseDTO> getProducts(
            @Parameter(description = "Page number (starts from 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of products per page", example = "2")
            @RequestParam(defaultValue = "2") int size,

            @Parameter(description = "Field used for sorting", example = "id")
            @RequestParam(defaultValue = "id") String sortBy) {
        return productService.getProductsAsDTO(page, size, sortBy);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get product by ID",
            description = "Fetches a specific product using its unique product ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product ID"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ProductResponseDTO getProductById(
            @Parameter(description = "Unique Id of the Product")
            @PathVariable Long id) {
        return productService.getProductByIdAsDTO(id);
    }

//    @PutMapping("/{id}")
//    public Product updateProductById(@PathVariable Long id, @Valid @RequestBody Product product) {
//        return productService.updateProductById(id, product);
//    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update product",
            description = "Updates an existing product. Admin access required."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ProductResponseDTO updateProduct(
            @Parameter(description = "Unique ID of the product", example = "1")
            @PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        Product product=productService.updateProduct(id, request);
        return productService.convertToResponseDTO(product);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete product",
            description = "Delete an product. Admin access required."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Void> deleteProductById(
            @Parameter(description = "Unique ID of the product", example = "1")
            @PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search products by name",
            description = "Searches for products whose names match the provided search keyword"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid or missing search keyword"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public List<ProductResponseDTO> searchProducts(
            @Parameter(description = "Product name or keyword to search", example = "Laptop")
            @RequestParam String name) {
        return productService.searchProductsAsDTO(name);
    }

    @GetMapping("/filter")
    @Operation(
            summary = "Filter products by price range",
            description = "Retrieves products whose prices fall between the specified minimum and maximum prices"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products filtered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid price range"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public List<ProductResponseDTO> filterProductsByPrice(
            @Parameter(description = "Minimum product price", example = "500.0")
            @RequestParam Double minPrice,

            @Parameter(description = "Maximum product price", example = "2000.0")
            @RequestParam Double maxPrice) {
        return productService.filterProductsByPriceAsDTO(minPrice, maxPrice);
    }

    @GetMapping("/list")
    @Operation(
            summary = "Search and filter products",
            description = "Searches products by name, filters by price range, and supports pagination and sorting"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid search, filter, or pagination parameters"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Page<ProductResponseDTO> searchAndFilter(
            @Parameter(description = "Product name to search", example = "Laptop")
            @RequestParam(required = false) String name,

            @Parameter(description = "Minimum product price", example = "500.0")
            @RequestParam(required = false) Double minPrice,

            @Parameter(description = "Maximum product price", example = "5000.0")
            @RequestParam(required = false) Double maxPrice,

            @Parameter(description = "Page number (starts from 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of products per page", example = "2")
            @RequestParam(defaultValue = "2") int size,

            @Parameter(description = "Field used for sorting", example = "id")
            @RequestParam(defaultValue = "id") String sortBy) {
        return productService.searchAndFilterProductsAsDTO(name, minPrice, maxPrice, page, size, sortBy);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(
            summary = "Get products by category ID",
            description = "Retrieves all products associated with the specified category ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid category ID"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public List<ProductResponseDTO> getProductsById(
            @Parameter(description = "Unique ID of the category", example = "1")
            @PathVariable("categoryId") Long categoryId) {
        return productService.getProductsByIdAsDTO(categoryId);
    }
}
