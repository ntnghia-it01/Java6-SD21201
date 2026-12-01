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

// Restful API
// SOAP => xml

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "orders")
public class OrderEntity {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
    private Integer id;
	
	@Column(name = "address", nullable = false, columnDefinition = "NVARCHAR (MAX)")
	private String address;
	
	@Column(name = "status", nullable = false)
	private int status = 0;
	
	@Column(name = "total_amount", nullable = false)
	private int totalAmount = 0;
	
	@Column(name = "created_at", nullable = false, columnDefinition = "DATETIME2 (7)")
	private LocalDate createdAt;
	
	@Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME2 (7)")
	private LocalDate updatedAt;
	
	@ManyToOne
	@JoinColumn(name = "user_id")
	private UserEntity userEntity;
	
	@OneToMany(mappedBy = "orderEntity")
	private List<OrderItemEntity> orderItemEntities;
}


//CREATE TABLE [dbo].[orders] (
//	    [id]           INT            IDENTITY (1, 1) NOT NULL,
//	    [user_id]      INT            NOT NULL,
//	    [address]      NVARCHAR (MAX) NOT NULL,
//	    [status]       INT            DEFAULT ((0)) NOT NULL,
//	    [total_amount] INT            DEFAULT ((0)) NOT NULL,
//	    [created_at]   DATETIME2 (7)  DEFAULT (sysdatetime()) NOT NULL,
//	    [updated_at]   DATETIME2 (7)  DEFAULT (sysdatetime()) NOT NULL,
//	    PRIMARY KEY CLUSTERED ([id] ASC),
//	    FOREIGN KEY ([user_id]) REFERENCES [dbo].[users] ([id])
//	);
//
