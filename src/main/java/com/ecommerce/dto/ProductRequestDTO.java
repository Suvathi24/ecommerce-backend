package com.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequestDTO {
    @NotBlank(message = "Product Name is required")
    @Schema(description = "Name Of the Product", example = "Laptop")
    private String name;

    @NotNull(message = "Product price is required")
    @PositiveOrZero(message = "Product price cannot be negative")
    @Schema(description = "Price of the Product", example = "30000")
    private Double price;

    @NotNull(message = "Product quantity is required")
    @PositiveOrZero(message = "Product quantity cannot be negative")
    @Schema(description = "Available product quantity", example = "10")
    private Integer quantity;

    @NotNull(message = "Category Id is required")
    @Schema(description = "Category Id of the Product", example = "1")
    private Long categoryId;
}
