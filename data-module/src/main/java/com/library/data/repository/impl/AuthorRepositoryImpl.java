package com.library.data.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.library.data.model.Author;
import com.library.data.repository.AuthorRepository;
import com.library.data.util.DataPathResolver;
import com.library.data.util.JsonFileHandler;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AuthorRepositoryImpl implements AuthorRepository {

    private static final String FILE_PATH = DataPathResolver.resolve("authors.json");
    private final JsonFileHandler<Author> handler;

    public AuthorRepositoryImpl() {
        this.handler = new JsonFileHandler<>(FILE_PATH, new TypeReference<>() {});
    }

    @Override
    public void save(Author author) {
        List<Author> authors = handler.readAll();
        authors.add(author);
        handler.writeAll(authors);
    }

    @Override
    public Optional<Author> findById(String id) {
        return handler.readAll().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Author> findAll() {
        return handler.readAll();
    }

    @Override
    public void update(Author updated) {
        List<Author> authors = handler.readAll().stream()
                .map(a -> a.getId().equals(updated.getId()) ? updated : a)
                .collect(Collectors.toList());
        handler.writeAll(authors);
    }

    @Override
    public void deleteById(String id) {
        List<Author> authors = handler.readAll().stream()
                .filter(a -> !a.getId().equals(id))
                .collect(Collectors.toList());
        handler.writeAll(authors);
    }

    @Override
    public List<Author> searchByName(String nameKeyword) {
        String kw = nameKeyword.toLowerCase();
        return handler.readAll().stream()
                .filter(a -> a.getName().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }
}
