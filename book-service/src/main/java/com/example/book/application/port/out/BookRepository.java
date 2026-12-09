package com.example.book.application.port.out;

import com.example.book.domain.model.Book;
import java.util.List;
import java.util.Optional;


public interface BookRepository{
    Book save (Book book);
    Optional<Book> findById(Long id);
    List <Book> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
    boolean existsByIsbn(String isbn);
}