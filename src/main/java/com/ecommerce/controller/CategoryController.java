package com.ecommerce.controller;

import com.ecommerce.dto.CategoryRequestDTO;
import com.ecommerce.dto.CategoryResponseDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService=categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a category",
            description = "Creates a new product category"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Category created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid category details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponseDTO createCategory(@Valid @RequestBody CategoryRequestDTO request) {
        Category category=new Category();
        category.setName(request.getName());
        Category response=categoryService.saveCategory(category);
        return convertToResponseDTO(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all categories",
            description = "Retrieves all available product categories"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categories retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryService.getAllCategories().stream().map(this::convertToResponseDTO).toList();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get category by ID",
            description = "Retrieves a specific category using its unique ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid category ID"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public CategoryResponseDTO getCategory(
            @Parameter(description = "Unique ID of the category", example = "1")
            @PathVariable Long id) {
        Category response=categoryService.getCategoryById(id);
        return convertToResponseDTO(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update category",
            description = "Updates an existing category using its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category updated successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponseDTO updateCategory(
            @Parameter(description = "Category ID", example = "1")
            @PathVariable Long id,

            @Valid @RequestBody CategoryRequestDTO request) {
        Category category=new Category();
        category.setName(request.getName());
        Category response=categoryService.updateCategory(id, category);
        return convertToResponseDTO(response);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete category",
            description = "Deletes an existing category using its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Category deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCategory(
            @Parameter(description = "Category ID", example = "1")
            @PathVariable Long id) {
        categoryService.deleteCategory(id);
    }

    public CategoryResponseDTO convertToResponseDTO(Category category) {
        CategoryResponseDTO responseDTO=new CategoryResponseDTO();
        responseDTO.setId(category.getId());
        responseDTO.setName(category.getName());
        return responseDTO;
    }
}
