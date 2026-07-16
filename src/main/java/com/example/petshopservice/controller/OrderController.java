package com.example.petshopservice.controller;

import com.example.petshopservice.dto.MapperUtil;
import com.example.petshopservice.dto.OrderDTO;
import com.example.petshopservice.dto.OrderItemDTO;
import com.example.petshopservice.model.Order;
import com.example.petshopservice.model.OrderItem;
import com.example.petshopservice.model.Product;
import com.example.petshopservice.repository.OrderItemRepository;
import com.example.petshopservice.repository.OrderRepository;
import com.example.petshopservice.repository.ProductRepository;
import com.example.petshopservice.service.AuthServiceClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final AuthServiceClient authServiceClient;

    public OrderController(OrderRepository orderRepository,
                           OrderItemRepository orderItemRepository,
                           ProductRepository productRepository,
                           AuthServiceClient authServiceClient) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.authServiceClient = authServiceClient;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestBody(required = false) Order order) {
        if (sessionId == null || !authServiceClient.isAuthenticated(sessionId)) {
            return ResponseEntity.status(401).body(Map.of("error", "Non autenticato"));
        }
        String role = authServiceClient.getRole(sessionId);
        if (!"ROLE_CLIENTE".equals(role) && !"ROLE_OWNER".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Accesso negato"));
        }
        Long userId = authServiceClient.getUserId(sessionId);
        Order newOrder = new Order();
        newOrder.setUserId(userId.intValue());
        newOrder.setStatus("IN_ATTESA");
        return ResponseEntity.ok(MapperUtil.toOrderDTO(orderRepository.save(newOrder)));
    }

    @GetMapping
    public ResponseEntity<?> getAllOrders(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        if (sessionId == null || !authServiceClient.isAuthenticated(sessionId)) {
            return ResponseEntity.status(401).body(Map.of("error", "Non autenticato"));
        }
        if (!"ROLE_OWNER".equals(authServiceClient.getRole(sessionId))) {
            return ResponseEntity.status(403).body(Map.of("error", "Accesso negato"));
        }
        List<OrderDTO> orders = orderRepository.findAll()
                .stream()
                .map(o -> enrichOrder(o))
                .collect(Collectors.toList());
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/mine")
    public ResponseEntity<?> getMyOrders(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        if (sessionId == null || !authServiceClient.isAuthenticated(sessionId)) {
            return ResponseEntity.status(401).body(Map.of("error", "Non autenticato"));
        }
        Long userId = authServiceClient.getUserId(sessionId);
        List<OrderDTO> orders = orderRepository.findByUserId(userId.intValue())
                .stream()
                .map(o -> enrichOrder(o))
                .collect(Collectors.toList());
        return ResponseEntity.ok(orders);
    }

    // Aggiunge la lista degli articoli all'OrderDTO
    private OrderDTO enrichOrder(Order order) {
        OrderDTO dto = MapperUtil.toOrderDTO(order);
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        List<OrderItemDTO> itemDTOs = items.stream()
                .map(item -> {
                    String productName = productRepository.findById(item.getProductId())
                            .map(Product::getName)
                            .orElse("Prodotto non trovato");
                    return MapperUtil.toOrderItemDTO(item, productName);
                })
                .collect(Collectors.toList());
        dto.setItems(itemDTOs);
        return dto;
    }
}