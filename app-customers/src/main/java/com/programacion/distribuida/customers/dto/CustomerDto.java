package com.programacion.distribuida.customers.dto;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter 
@Setter
@Builder
@Serdeable
public class CustomerDto {

    private Integer id;
    private String name;
    private String email;
    private List<PurchaseOrderDto> purchaseOrders;
}
