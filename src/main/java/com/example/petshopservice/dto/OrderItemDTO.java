package com.example.petshopservice.dto;

import lombok.Data;

@Data
public class OrderItemDTO {
    private Integer productId;
    private String productName;
    private Integer quantity;
}