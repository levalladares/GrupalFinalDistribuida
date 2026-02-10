package com.programacion.distribuida.customers.dto;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter 
@Setter
@Builder
@Serdeable
public class PurchaseOrderDto {

    private Integer id;
    private LocalDate placedOn;
    private LocalDate deliveredOn;
    private BigDecimal total;
    private Integer status;
}
