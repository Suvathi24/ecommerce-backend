package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequestDTO {
    @NotBlank(message = "Category name cannot be empty")
    @Size(min = 3, max = 50,
            message = "Category name must be between 3 and 50 characters")
    String name;
}
