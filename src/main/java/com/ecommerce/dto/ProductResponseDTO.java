package com.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductResponseDTO {
    @Schema(description = "Unique ID of the product", example = "1")
    private Long id;

    @Schema(description = "Name of the product", example = "Laptop")
    private String name;

    @Schema(description = "Price of the product", example = "50000")
    private Double price;

    @Schema(description = "Available product quantity", example = "10")
    private Integer quantity;

    @Schema(description = "ID of the product category", example = "1")
    private Long categoryId;
}
