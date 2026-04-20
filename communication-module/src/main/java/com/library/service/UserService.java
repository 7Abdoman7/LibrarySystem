package com.library.service;

import com.library.data.model.User;
import com.library.data.model.User.UserRole;
import com.library.data.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(String name, String email, String phone, UserRole role) {
        userRepository.findByEmail(email).ifPresent(u -> {
            throw new RuntimeException("Email already registered: " + email);
        });
        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .email(email)
                .phone(phone)
                .role(role == null ? UserRole.MEMBER : role)
                .registeredAt(LocalDate.now())
                .build();
        userRepository.save(user);
        log.info("Registered user: {} ({})", name, email);
        return user;
    }

    public User getUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void updateUser(User user) {
        userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found: " + user.getId()));
        userRepository.update(user);
        log.info("Updated user: {}", user.getId());
    }

    public void removeUser(String id) {
        userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        userRepository.deleteById(id);
        log.info("Deleted user: {}", id);
    }
}
