package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.dto.CustomerDto;
import com.programacion.distribuida.customers.dto.PurchaseOrderDto;
import com.programacion.distribuida.customers.repo.CustomersRepository;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Inject;

import java.util.List;

@Controller("/customers")
@Transactional
public class CustomerRestController {

    @Inject
    private CustomersRepository customersRepository;

    @Get(produces = MediaType.APPLICATION_JSON)
    public List<CustomerDto> findAll() {
        return customersRepository.findAll()
                .stream()
                .map(customer -> {

                    var purchaseOrders = customer.getPurchaseOrders().stream()
                            .map(order -> PurchaseOrderDto.builder()
                                    .id(order.getId())
                                    .placedOn(order.getPlacedOn())
                                    .deliveredOn(order.getDeliveredOn())
                                    .total(order.getTotal())
                                    .status(order.getStatus())
                                    .build())
                            .toList();

                    return CustomerDto.builder()
                            .id(customer.getId())
                            .name(customer.getName())
                            .email(customer.getEmail())
                            .purchaseOrders(purchaseOrders)
                            .build();
                })
                .toList();
    }
}
