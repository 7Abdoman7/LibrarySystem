package com.library.service;

import com.library.data.model.Book;
import com.library.data.repository.AuthorRepository;
import com.library.data.repository.BookRepository;
import com.library.dto.BookDTO;
import com.library.exception.BookNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for book management operations.
 */
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository   bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository   = bookRepository;
        this.authorRepository = authorRepository;
    }

    public void addBook(Book book) {
        log.info("Adding book: {}", book.getTitle());
        bookRepository.save(book);
    }

    public BookDTO getBook(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return toDTO(book);
    }

    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<BookDTO> searchByTitle(String keyword) {
        return bookRepository.searchByTitle(keyword).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void updateBook(Book book) {
        bookRepository.findById(book.getId())
                .orElseThrow(() -> new BookNotFoundException(book.getId()));
        bookRepository.update(book);
        log.info("Updated book: {}", book.getId());
    }

    public void removeBook(String id) {
        bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        bookRepository.deleteById(id);
        log.info("Deleted book: {}", id);
    }

    private BookDTO toDTO(Book book) {
        String authorName = (book.getAuthorId() != null)
                ? authorRepository.findById(book.getAuthorId())
                        .map(a -> a.getName())
                        .orElse("Unknown Author")
                : "Unknown Author";

        return BookDTO.builder()
                .id(book.getId())
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .authorId(book.getAuthorId())
                .authorName(authorName)
                .genre(book.getGenre())
                .publishedYear(book.getPublishedYear())
                .totalCopies(book.getTotalCopies())
                .availableCopies(book.getAvailableCopies())
                .build();
    }
}
