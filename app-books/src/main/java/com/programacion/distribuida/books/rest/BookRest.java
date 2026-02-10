package com.programacion.distribuida.books.rest;

import com.programacion.distribuida.books.dto.BookDto;
import com.programacion.distribuida.books.servicios.ServicioBooks;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response; // Importante para devolver 404
import java.util.List;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookRest {

    @Inject
    ServicioBooks servicioBooks;

    @GET
    public List<BookDto> findAll() {
        return servicioBooks.findAllBooks();
    }

    @GET
    @Path("/{isbn}")
    public Response findById(@PathParam("isbn") String isbn) {
        BookDto book = servicioBooks.findBookById(isbn);
        if (book == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(book).build();
    }

    @POST
    public void insert(BookDto book) {
        servicioBooks.createBook(book);
    }

    @PUT
    @Path("/{isbn}")
    public void update(@PathParam("isbn") String isbn, BookDto book) {
        servicioBooks.updateBook(isbn, book);
    }

    @DELETE
    @Path("/{isbn}")
    public void delete(@PathParam("isbn") String isbn) {
        servicioBooks.deleteBook(isbn);
    }
}