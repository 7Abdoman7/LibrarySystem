package com.library.app;

import com.library.data.db.DatabaseSeeder;
import com.library.data.repository.impl.AuthorRepositoryImpl;
import com.library.data.repository.impl.BookRepositoryImpl;
import com.library.data.repository.impl.LoanRepositoryImpl;
import com.library.data.repository.impl.UserRepositoryImpl;
import com.library.service.AuthorService;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.UserService;

/**
 * Creates and holds the application's shared services.
 * On construction the SQLite database is initialised (schema + seed data if needed).
 */
public class LibraryContext {

    private final BookService bookService;
    private final AuthorService authorService;
    private final UserService userService;
    private final LoanService loanService;

    public LibraryContext() {
        // Ensure the DB exists, tables are created, and seed data is loaded on first run
        DatabaseSeeder.seedIfNeeded();

        BookRepositoryImpl bookRepository = new BookRepositoryImpl();
        AuthorRepositoryImpl authorRepository = new AuthorRepositoryImpl();
        UserRepositoryImpl userRepository = new UserRepositoryImpl();
        LoanRepositoryImpl loanRepository = new LoanRepositoryImpl();

        this.bookService = new BookService(bookRepository, authorRepository);
        this.authorService = new AuthorService(authorRepository);
        this.userService = new UserService(userRepository);
        this.loanService = new LoanService(loanRepository, bookRepository, userRepository);
    }

    public BookService getBookService() {
        return bookService;
    }

    public AuthorService getAuthorService() {
        return authorService;
    }

    public UserService getUserService() {
        return userService;
    }

    public LoanService getLoanService() {
        return loanService;
    }
}
