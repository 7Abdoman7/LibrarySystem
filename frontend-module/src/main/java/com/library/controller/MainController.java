package com.library.controller;

import com.library.data.repository.impl.BookRepositoryImpl;
import com.library.data.repository.impl.AuthorRepositoryImpl;
import com.library.data.repository.impl.UserRepositoryImpl;
import com.library.data.repository.impl.LoanRepositoryImpl;
import com.library.service.BookService;
import com.library.service.AuthorService;
import com.library.service.UserService;
import com.library.service.LoanService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**
 * Root controller that manages sidebar navigation and page swapping.
 * Instantiates all services once and passes them to child controllers.
 */
public class MainController {

    @FXML private StackPane contentPane;
    @FXML private Button btnDashboard;
    @FXML private Button btnBooks;
    @FXML private Button btnAuthors;
    @FXML private Button btnUsers;
    @FXML private Button btnLoans;

    // ── Services (shared singletons within this session) ──────────────────
    private final BookService    bookService;
    private final AuthorService  authorService;
    private final UserService    userService;
    private final LoanService    loanService;

    private Button activeNavButton;

    public MainController() {
        BookRepositoryImpl  bookRepo   = new BookRepositoryImpl();
        AuthorRepositoryImpl authorRepo = new AuthorRepositoryImpl();
        UserRepositoryImpl  userRepo   = new UserRepositoryImpl();
        LoanRepositoryImpl  loanRepo   = new LoanRepositoryImpl();

        this.bookService   = new BookService(bookRepo, authorRepo);
        this.authorService = new AuthorService(authorRepo);
        this.userService   = new UserService(userRepo);
        this.loanService   = new LoanService(loanRepo, bookRepo, userRepo);
    }

    @FXML
    public void initialize() {
        activeNavButton = btnDashboard;
        showDashboard();
    }

    // ── Navigation handlers ────────────────────────────────────────────────

    @FXML private void showDashboard() {
        activateNav(btnDashboard);
        loadPage("/com/library/fxml/dashboard.fxml", ctrl -> {
            if (ctrl instanceof DashboardController dc) {
                dc.init(bookService, loanService, userService);
            }
        });
    }

    @FXML private void showBooks() {
        activateNav(btnBooks);
        loadPage("/com/library/fxml/books.fxml", ctrl -> {
            if (ctrl instanceof BooksController bc) {
                bc.init(bookService, authorService);
            }
        });
    }

    @FXML private void showAuthors() {
        activateNav(btnAuthors);
        loadPage("/com/library/fxml/authors.fxml", ctrl -> {
            if (ctrl instanceof AuthorsController ac) {
                ac.init(authorService);
            }
        });
    }

    @FXML private void showUsers() {
        activateNav(btnUsers);
        loadPage("/com/library/fxml/users.fxml", ctrl -> {
            if (ctrl instanceof UsersController uc) {
                uc.init(userService);
            }
        });
    }

    @FXML private void showLoans() {
        activateNav(btnLoans);
        loadPage("/com/library/fxml/loans.fxml", ctrl -> {
            if (ctrl instanceof LoansController lc) {
                lc.init(loanService, bookService, userService);
            }
        });
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private void activateNav(Button target) {
        if (activeNavButton != null) {
            activeNavButton.getStyleClass().remove("active");
        }
        target.getStyleClass().add("active");
        activeNavButton = target;
    }

    @FunctionalInterface
    private interface ControllerInitializer {
        void init(Object controller);
    }

    private void loadPage(String fxmlPath, ControllerInitializer initializer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node page = loader.load();
            initializer.init(loader.getController());
            contentPane.getChildren().setAll(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
