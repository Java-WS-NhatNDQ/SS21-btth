package com.re.btth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MedicineRequest {
    @NotBlank(message = "Medicine name is required")
    private String name;

    private String description;
    private String manufacturer;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    @NotNull(message = "Quantity in stock is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantityInStock;
}
