package com.ecommerce.service;


import com.ecommerce.dto.ProductResponseDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.CategoryNotFoundException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.dto.ProductRequestDTO;
import com.ecommerce.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.DoubleBuffer;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<ProductResponseDTO> getAllProductsAsDTO() {
        List<Product> products=productRepository.findAll();
        return products.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public Page<Product> getProducts(int page, int size, String sortBy) {
        Pageable pageable= PageRequest.of(page, size, Sort.by(sortBy).ascending());
        return productRepository.findAll(pageable);
    }

    public Page<ProductResponseDTO> getProductsAsDTO(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<Product> products=productRepository.findAll(pageable);
        return products.map(this::convertToResponseDTO);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElseThrow(() ->
                new ProductNotFoundException("Product not found with id: " + id));
    }

    public ProductResponseDTO getProductByIdAsDTO(Long id) {
        System.out.println("DevTools restart test");
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        return convertToResponseDTO(product);
    }

    public Product updateProductById(Long id, @Valid Product updatedProduct) {
        Product existingProduct=productRepository.findById(id).orElseThrow(() ->
                new ProductNotFoundException("Product not found with id: " + id));
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setQuantity(updatedProduct.getQuantity());
        existingProduct.setCategory(updatedProduct.getCategory());
        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<ProductResponseDTO> searchProductsAsDTO(String name) {
        List<Product> products=productRepository.findByNameContainingIgnoreCase(name);
        return products.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public List<Product> filterProductsByPrice(Double minPrice, Double maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    public List<ProductResponseDTO> filterProductsByPriceAsDTO(Double minPrice, Double maxPrice) {
        List<Product> products=productRepository.findByPriceBetween(minPrice, maxPrice);
        return products.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public Page<Product> searchAndFilterProducts(String name, Double minPrice, Double maxPrice,
                                                 int page, int size, String sortBy) {
        Pageable pageable=PageRequest.of(page, size, Sort.by(sortBy).ascending());
        return productRepository.searchAndFilterProducts(name, minPrice, maxPrice, pageable);
    }

    public Page<ProductResponseDTO> searchAndFilterProductsAsDTO(String name, Double minPrice, Double maxPrice,
                                                                 int page, int size, String sortBy) {
        Pageable pageable=PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<Product> products=productRepository.searchAndFilterProducts(name, minPrice, maxPrice, pageable);
        return products.map(this::convertToResponseDTO);
    }

    public List<Product> getProductsById(Long categoryId) {
        return productRepository.findByCategory_Id(categoryId);
    }

    public List<ProductResponseDTO> getProductsByIdAsDTO(Long categoryId) {
        List<Product> products=productRepository.findByCategory_Id(categoryId);
        return products.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    //category
    @Transactional
    public Product createProduct(ProductRequestDTO request) {
        Category category=categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException("Category Id Not Found : " + request.getCategoryId()));
        Product product=new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(category);

        return productRepository.save(product);
    }

    public ProductResponseDTO convertToResponseDTO(Product product) {
        ProductResponseDTO productResponseDTO=new ProductResponseDTO();
        productResponseDTO.setId(product.getId());
        productResponseDTO.setName(product.getName());
        productResponseDTO.setPrice(product.getPrice());
        productResponseDTO.setQuantity(product.getQuantity());
        if (product.getCategory()!=null) {
            productResponseDTO.setCategoryId(product.getCategory().getId());
        }

        return productResponseDTO;
    }

    public Product updateProduct(Long id, ProductRequestDTO request) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product id not found : " + id));
        Category category=categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException("Category Id not found : " + request.getCategoryId()));

        existingProduct.setName(request.getName());
        existingProduct.setQuantity(request.getQuantity());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setCategory(category);
        return productRepository.save(existingProduct);
    }

}
