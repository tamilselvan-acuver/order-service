package com.acuver.orderservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "order_events")
public class OrderEvent {

    @Id
    private String id;

    private Long orderId;
    private String eventType;
    private String payload;
    private LocalDateTime createdAt;
}