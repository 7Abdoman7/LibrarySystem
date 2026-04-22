package com.library.data.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.library.data.model.Book;
import com.library.data.repository.BookRepository;
import com.library.data.util.DataPathResolver;
import com.library.data.util.JsonFileHandler;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BookRepositoryImpl implements BookRepository {

    private static final String FILE_PATH = DataPathResolver.resolve("books.json");
    private final JsonFileHandler<Book> handler;

    public BookRepositoryImpl() {
        this.handler = new JsonFileHandler<>(FILE_PATH, new TypeReference<>() {});
    }

    @Override
    public void save(Book book) {
        List<Book> books = handler.readAll();
        books.add(book);
        handler.writeAll(books);
    }

    @Override
    public Optional<Book> findById(String id) {
        return handler.readAll().stream()
                .filter(b -> b.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Book> findAll() {
        return handler.readAll();
    }

    @Override
    public void update(Book updated) {
        List<Book> books = handler.readAll().stream()
                .map(b -> b.getId().equals(updated.getId()) ? updated : b)
                .collect(Collectors.toList());
        handler.writeAll(books);
    }

    @Override
    public void deleteById(String id) {
        List<Book> books = handler.readAll().stream()
                .filter(b -> !b.getId().equals(id))
                .collect(Collectors.toList());
        handler.writeAll(books);
    }

    @Override
    public List<Book> findByGenre(String genre) {
        return handler.readAll().stream()
                .filter(b -> genre.equalsIgnoreCase(b.getGenre()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> findByAuthorId(String authorId) {
        return handler.readAll().stream()
                .filter(b -> authorId.equals(b.getAuthorId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> findAvailable() {
        return handler.readAll().stream()
                .filter(b -> b.getAvailableCopies() > 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> searchByTitle(String titleKeyword) {
        String kw = titleKeyword.toLowerCase();
        return handler.readAll().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }
}
