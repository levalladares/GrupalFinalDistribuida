package com.distribuida.app.recommend.rest;

import com.distribuida.app.recommend.dto.BookRecDto;
import com.distribuida.app.recommend.servicios.BooksAiService;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;

import java.util.List;

@Controller("/recommend")
public class BookRecommendRest {
    final BooksAiService service;

    public BookRecommendRest(BooksAiService service) {
        this.service = service;
    }

    @Get(produces = MediaType.APPLICATION_JSON)
    public List<BookRecDto> recommend(@QueryValue(value = "title") String title) {
        return service.recomendar(title);
    }

}
