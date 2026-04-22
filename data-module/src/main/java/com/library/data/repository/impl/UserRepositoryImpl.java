package com.library.data.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.library.data.model.User;
import com.library.data.repository.UserRepository;
import com.library.data.util.DataPathResolver;
import com.library.data.util.JsonFileHandler;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserRepositoryImpl implements UserRepository {

    private static final String FILE_PATH = DataPathResolver.resolve("users.json");
    private final JsonFileHandler<User> handler;

    public UserRepositoryImpl() {
        this.handler = new JsonFileHandler<>(FILE_PATH, new TypeReference<>() {});
    }

    @Override
    public void save(User user) {
        List<User> users = handler.readAll();
        users.add(user);
        handler.writeAll(users);
    }

    @Override
    public Optional<User> findById(String id) {
        return handler.readAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        return handler.readAll();
    }

    @Override
    public void update(User updated) {
        List<User> users = handler.readAll().stream()
                .map(u -> u.getId().equals(updated.getId()) ? updated : u)
                .collect(Collectors.toList());
        handler.writeAll(users);
    }

    @Override
    public void deleteById(String id) {
        List<User> users = handler.readAll().stream()
                .filter(u -> !u.getId().equals(id))
                .collect(Collectors.toList());
        handler.writeAll(users);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return handler.readAll().stream()
                .filter(u -> email.equalsIgnoreCase(u.getEmail()))
                .findFirst();
    }
}
