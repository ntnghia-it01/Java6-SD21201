package com.fpoly.java6.entities;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "order_items")
public class OrderItemEntity {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
    private Integer id;
	
	@Column(name = "quantity", nullable = false)
    private Integer quantity;
	
	@Column(name = "unit_price", nullable = false)
    private Integer unitPrice; 
	
	@ManyToOne
	@JoinColumn(name = "order_id")
	private OrderEntity orderEntity;
	
	@ManyToOne
	@JoinColumn(name = "product_id")
	private ProductEntity productEntity;

	@OneToMany(mappedBy = "orderItemEntity")
	private List<ReviewEntity> reviewEntities;
}
//CREATE TABLE [dbo].[order_items] (
//	    [id]         INT IDENTITY (1, 1) NOT NULL,
//	    [order_id]   INT NOT NULL,
//	    [product_id] INT NOT NULL,
//	    [quantity]   INT NOT NULL,
//	    [unit_price] INT NOT NULL,
//	    PRIMARY KEY CLUSTERED ([id] ASC),
//	    FOREIGN KEY ([order_id]) REFERENCES [dbo].[orders] ([id]) ON DELETE CASCADE,
//	    FOREIGN KEY ([product_id]) REFERENCES [dbo].[products] ([id])
//	);
//
