package com.example.books.service;

import com.example.books.model.Book;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


@Service
public class BookService {
    
    private static final Logger logger = Logger.getLogger(BookService.class.getName());
    
    private final RestTemplate restTemplate;
    private final String API_URL = "http://localhost:8081/books";

    @Autowired
    public BookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    

    public List<Book> getAllBooks() {
        try {
            Book[] booksArray = restTemplate.getForObject(
                API_URL, 
                Book[].class
            );
            List<Book> books = Arrays.asList(booksArray != null ? booksArray : new Book[0]);
            logger.log(Level.INFO, "Se obtuvieron {0} libros", books.size());
            return books;
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error obteniendo libros", e);
            return List.of();
        }
    }
    

    public Book getBookByIsbn(String isbn) {
        try {
            Book book = restTemplate.getForObject(
                API_URL + "/" + isbn, 
                Book.class
            );
            logger.log(Level.INFO, "Libro obtenido: {0}", isbn);
            return book;
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error obteniendo libro " + isbn, e);
            return null;
        }
    }
    

    public void updateBook(String isbn, Book book) {
        try {
            restTemplate.put(
                API_URL + "/" + isbn, 
                book
            );
            logger.log(Level.INFO, "Libro actualizado: {0}", isbn);
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error actualizando libro", e);
            throw new RuntimeException("Error actualizando libro: " + e.getMessage(), e);
        }
    }
}
