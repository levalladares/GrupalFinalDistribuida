package com.programacion.distribuida.books.servicios;

import com.programacion.distribuida.books.db.Book;
import com.programacion.distribuida.books.db.Inventory;
import com.programacion.distribuida.books.dto.BookDto;
import com.programacion.distribuida.books.repo.BookRepository;
import com.programacion.distribuida.books.repo.InventoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional; // Jakarta estándar
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional; // Necesario para lógica manual

@ApplicationScoped
public class ServicioBooks {

    @Inject
    BookRepository bookRepository;

    @Inject
    InventoryRepository inventoryRepository;

    @Inject
    ModelMapper modelMapper;

    @Transactional
    public void createBook(BookDto bookDto) {
        Book book = modelMapper.map(bookDto, Book.class);
        // CAMBIO: Panache "persist()" -> Jakarta "create()" (del repo manual)
        bookRepository.create(book);

        Inventory inventory = new Inventory();
        inventory.setBook(book);
        inventory.setSold(bookDto.getInventorySold());
        inventory.setSupplied(bookDto.getInventorySupplied());
        // CAMBIO: Panache "persist()" -> Jakarta "create()"
        inventoryRepository.create(inventory);
    }

    // CAMBIO AQUÍ: Integer id -> String id
    @Transactional
    public void updateBook(String id, BookDto bookDto) {
        Book book = bookRepository.findById(id); // Ahora sí coincide (String con String)

        if (book != null) {
            book.setTitle(bookDto.getTitle());
            book.setPrice(bookDto.getPrice());

            Inventory inventory = inventoryRepository.findById(id);
            if (inventory != null) {
                inventory.setSold(bookDto.getInventorySold());
                inventory.setSupplied(bookDto.getInventorySupplied());
            }
        }
    }

    // CAMBIO AQUÍ: Integer id -> String id
    @Transactional
    public void deleteBook(String id) {
        bookRepository.delete(id);
    }

    // CAMBIO AQUÍ: Integer id -> String id
    public BookDto findBookById(String id) {
        Book book = bookRepository.findById(id);
        if (book == null) return null;
        return modelMapper.map(book, BookDto.class);
    }

    public List<BookDto> findAllBooks() {
        // CAMBIO: streamAll() -> findAll().stream()
        return bookRepository.findAll().stream()
                .map(book -> modelMapper.map(book, BookDto.class))
                .toList();
    }
}