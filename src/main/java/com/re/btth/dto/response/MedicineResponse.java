package com.re.btth.dto.response;

import com.re.btth.entity.Medicine;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
public class MedicineResponse {
    private Long id;
    private String name;
    private String description;
    private String manufacturer;
    private BigDecimal price;
    private Integer quantityInStock;

    public static MedicineResponse fromMedicine(Medicine medicine) {
        return MedicineResponse.builder()
                .id(medicine.getId())
                .name(medicine.getName())
                .description(medicine.getDescription())
                .manufacturer(medicine.getManufacturer())
                .price(medicine.getPrice())
                .quantityInStock(medicine.getQuantityInStock())
                .build();
    }
}
