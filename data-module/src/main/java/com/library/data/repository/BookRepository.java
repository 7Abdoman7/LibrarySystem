package com.library.data.repository;

import com.library.data.model.Book;
import java.util.List;

public interface BookRepository extends Repository<Book, String> {
    List<Book> findByGenre(String genre);
    List<Book> findByAuthorId(String authorId);
    List<Book> findAvailable();
    List<Book> searchByTitle(String titleKeyword);
}
