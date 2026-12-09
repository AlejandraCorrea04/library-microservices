package com.example.book.application.port.in;

import com.example.book.domain.model.Book;


import java.util.List;
import java.util.Optional;

public interface BookUseCase{
    Book create(Book book);
    Book findById(Long id);
    List<Book> findAll();
    Book update(Long id, Book book);
    void deleteById(Long id);
    Book markAsLoaned(Long id);
    Book markAsReturned(Long id);
}