package com.programacion.distribuida.customers.repo;

import com.programacion.distribuida.customers.db.Customer;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

@Repository
public interface CustomersRepository extends JpaRepository<Customer, Integer> {
    // Micronaut Data JPA genera automáticamente las implementaciones
    // Los métodos de consulta se pueden agregar siguiendo la convención de nombres
}
