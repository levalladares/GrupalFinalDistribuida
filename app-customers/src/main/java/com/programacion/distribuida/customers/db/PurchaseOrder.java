package com.programacion.distribuida.customers.db;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "purchase_orders")
@Getter
@Setter
@Serdeable
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "placed_on")
    private LocalDate placedOn;

    @Column(name = "delivered_on")
    private LocalDate deliveredOn;

    private BigDecimal total;

    private Integer status;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;
}
