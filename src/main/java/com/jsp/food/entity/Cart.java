package com.jsp.food.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cart")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // which customer added it
    private Long customerId;
    private String customerName;

    // which meal
    private Long mealId;
    private String mealName;
    private Double mealPrice;

    // default quantity = 1
    private int quantity = 1;
}
