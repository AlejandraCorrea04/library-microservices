package com.example.book.application.usecase;

import com.example.book.application.port.in.BookUseCase;
import com.example.book.application.port.out.BookRepository;
import com.example.book.domain.exception.BookNotFoundException;
import com.example.book.domain.exception.ServiceUnavailableException;
import com.example.book.domain.model.Book;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class BookUseCaseImpl implements BookUseCase {

    private static final String CIRCUIT_BREAKER_NAME = "books";
    private final BookRepository bookRepository;

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "createFallback")
    public Book create(Book book){
        book.setId(null);
        if(book.getTitle()==null||book.getTitle().isBlank()){
            throw new IllegalArgumentException("Title is required");
        }
        if(book.getAuthor()==null||book.getAuthor().isBlank()){
            throw new IllegalArgumentException("Author is required");
        }
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new IllegalStateException("ISBN already exists: " + book.getIsbn());
        }
        return bookRepository.save(book);
    }

    @Override
    @Transactional(readOnly = true)
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "findByIdFallback")
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "findAllFallback")
    public java.util.List<Book> findAll() {
        return bookRepository.findAll();
    }
    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "updateFallback")
    public Book update(Long id,Book book) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setIsbn(book.getIsbn());
        return bookRepository.save(existing);
    }

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "deleteByIdFallback")
    public void deleteById(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "markAsLoanedFallback")
    public Book markAsLoaned(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        book.setAvailable(false);
        return bookRepository.save(book);
    }

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "markAsReturnedFallback")
    public Book markAsReturned(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        book.setAvailable(true);
        return bookRepository.save(book);
    }

    Book createFallback(Book book, Exception ex) {
        throw mapRejection(ex, "Cannot create book: persistence layer unavailable");
    }

    Book findByIdFallback(Long id, Exception ex) {
        throw mapRejection(ex, "Cannot fetch book " + id + ": persistence layer unavailable");
    }

    java.util.List<Book> findAllFallback(Exception ex) {
        throw mapRejection(ex, "Cannot list books: persistence layer unavailable");
    }

    Book updateFallback(Long id, Book book, Exception ex) {
        throw mapRejection(ex, "Cannot update book " + id + ": persistence layer unavailable");
    }

    void deleteByIdFallback(Long id, Exception ex) {
        throw mapRejection(ex, "Cannot delete book " + id + ": persistence layer unavailable");
    }

    Book markAsLoanedFallback(Long id, Exception ex) {
        throw mapRejection(ex, "Cannot loan book " + id + ": persistence layer unavailable");
    }

    Book markAsReturnedFallback(Long id, Exception ex) {
        throw mapRejection(ex, "Cannot return book " + id + ": persistence layer unavailable");
    }


    private static RuntimeException mapRejection(Exception cause, String persistenceMessage) {
        if (cause instanceof BookNotFoundException) {
            throw (BookNotFoundException) cause;
        }
        if (cause instanceof io.github.resilience4j.circuitbreaker.CallNotPermittedException) {
            throw new ServiceUnavailableException("Service temporarily unavailable: circuit breaker is open", cause);
        }
        throw new ServiceUnavailableException(persistenceMessage, cause);
    }
}
