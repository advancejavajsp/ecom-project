package com.jsp.ecom_app.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
@Getter
@Setter
@NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 2048)
    private String imageUrl;

    @Column(nullable = false)
    private double price;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private Integer quantity;
    @Enumerated(EnumType.STRING)
    private Category category;
}
