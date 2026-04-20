package com.library.data.repository;

import com.library.data.model.User;
import java.util.Optional;

public interface UserRepository extends Repository<User, String> {
    Optional<User> findByEmail(String email);
}
