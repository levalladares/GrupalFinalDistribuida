package com.programacion.distribuida.customers.repo;

import com.programacion.distribuida.customers.db.PurchaseOrder;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

@Repository
public interface PurchaseOrdersRepository extends JpaRepository<PurchaseOrder, Integer> {
    // Micronaut Data JPA genera automáticamente las implementaciones
}
