package com.example.petshopservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderDTO {
    private Integer id;
    private Integer userId;
    private String status;
    private List<OrderItemDTO> items;
}