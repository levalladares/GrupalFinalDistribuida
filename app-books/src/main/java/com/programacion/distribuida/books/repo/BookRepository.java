package com.programacion.distribuida.books.repo;

import com.programacion.distribuida.books.db.Book;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class BookRepository {

    @PersistenceContext(unitName = "BooksPU")
    private EntityManager em;

    // Buscar por ID (ISBN)
    public Book findById(String id) {
        return em.find(Book.class, id);
    }

    // Listar todos
    public List<Book> findAll() {
        return em.createQuery("SELECT b FROM Book b", Book.class).getResultList();
    }

    // Crear
    @Transactional
    public void create(Book book) {
        em.persist(book);
    }

    // Eliminar
    @Transactional
    public void delete(String id) {
        Book book = findById(id);
        if (book != null) {
            em.remove(book);
        }
    }

    // Actualizar (opcional si usas JPA conectado, pero útil tenerlo)
    @Transactional
    public void update(Book book) {
        em.merge(book);
    }
}