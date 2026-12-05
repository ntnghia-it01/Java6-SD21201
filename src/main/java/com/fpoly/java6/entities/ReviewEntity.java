package com.fpoly.java6.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "reviews")
public class ReviewEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id")
    private OrderItemEntity orderItemEntity;

    @Column(name = "rating", columnDefinition = "TINYINT")
    private Short rating;

    @Column(name = "comment", columnDefinition = "VARCHAR(MAX)")
    private String comment;

    @Column(name = "created_at", columnDefinition = "DATETIME2")
    private LocalDateTime createdAt;
}
