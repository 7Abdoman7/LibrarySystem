package com.library.service;

import com.library.data.model.Author;
import com.library.data.repository.AuthorRepository;
import com.library.exception.BookNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

public class AuthorService {

    private static final Logger log = LoggerFactory.getLogger(AuthorService.class);
    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public Author addAuthor(String name, String bio, String nationality) {
        Author author = Author.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .bio(bio)
                .nationality(nationality)
                .build();
        authorRepository.save(author);
        log.info("Added author: {}", name);
        return author;
    }

    public Author getAuthor(String id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found: " + id));
    }

    public List<Author> getAllAuthors() {
        return authorRepository.findAll();
    }

    public List<Author> searchByName(String keyword) {
        return authorRepository.searchByName(keyword);
    }

    public void updateAuthor(Author author) {
        authorRepository.findById(author.getId())
                .orElseThrow(() -> new RuntimeException("Author not found: " + author.getId()));
        authorRepository.update(author);
        log.info("Updated author: {}", author.getId());
    }

    public void removeAuthor(String id) {
        authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found: " + id));
        authorRepository.deleteById(id);
        log.info("Deleted author: {}", id);
    }
}
