package com.programacion.distribuida.books.repo;

import com.programacion.distribuida.books.db.Inventory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class InventoryRepository {

    @PersistenceContext(unitName = "BooksPU")
    private EntityManager em;

    // Buscar por ID
    public Inventory findById(String id) {
        return em.find(Inventory.class, id);
    }

    // Crear
    @Transactional
    public void create(Inventory inventory) {
        em.persist(inventory);
    }

    // Eliminar (por si acaso)
    @Transactional
    public void delete(String id) {
        Inventory inv = findById(id);
        if (inv != null) {
            em.remove(inv);
        }
    }
}