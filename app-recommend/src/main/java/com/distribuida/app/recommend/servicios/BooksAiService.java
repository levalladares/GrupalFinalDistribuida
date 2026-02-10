package com.distribuida.app.recommend.servicios;

import com.distribuida.app.recommend.dto.BookRecDto;

import java.util.List;

public interface BooksAiService {
    List<BookRecDto> recomendar (String title);
}
