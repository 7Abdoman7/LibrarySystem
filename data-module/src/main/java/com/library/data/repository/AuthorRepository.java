package com.library.data.repository;

import com.library.data.model.Author;

public interface AuthorRepository extends Repository<Author, String> {
    java.util.List<Author> searchByName(String nameKeyword);
}
