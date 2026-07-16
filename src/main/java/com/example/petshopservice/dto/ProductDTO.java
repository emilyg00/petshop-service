package com.example.petshopservice.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductDTO {
    private Integer id;
    private String name;
    private BigDecimal price;
    private Integer quantity;
}