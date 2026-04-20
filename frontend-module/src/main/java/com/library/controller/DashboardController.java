package com.library.controller;

import com.library.dto.LoanDTO;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.UserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

public class DashboardController {

    @FXML private Label     lblTotalBooks;
    @FXML private Label     lblAvailableBooks;
    @FXML private Label     lblActiveLoans;
    @FXML private Label     lblTotalUsers;

    @FXML private TableView<LoanDTO>         recentLoansTable;
    @FXML private TableColumn<LoanDTO,String> colLoanUser;
    @FXML private TableColumn<LoanDTO,String> colLoanBook;
    @FXML private TableColumn<LoanDTO,String> colBorrowDate;
    @FXML private TableColumn<LoanDTO,String> colDueDate;
    @FXML private TableColumn<LoanDTO,String> colStatus;

    public void init(BookService bookService, LoanService loanService, UserService userService) {
        // Stat counters
        int totalBooks     = bookService.getAllBooks().size();
        int availableBooks = (int) bookService.getAllBooks().stream()
                .filter(b -> b.getAvailableCopies() > 0).count();
        List<LoanDTO> active = loanService.getActiveLoans();
        int totalUsers     = userService.getAllUsers().size();

        lblTotalBooks.setText(String.valueOf(totalBooks));
        lblAvailableBooks.setText(String.valueOf(availableBooks));
        lblActiveLoans.setText(String.valueOf(active.size()));
        lblTotalUsers.setText(String.valueOf(totalUsers));

        // Recent loans table
        colLoanUser.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserName()));
        colLoanBook.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBookTitle()));
        colBorrowDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getBorrowDate() != null ? d.getValue().getBorrowDate().toString() : ""));
        colDueDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDueDate() != null ? d.getValue().getDueDate().toString() : ""));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().name() : ""));

        recentLoansTable.setItems(FXCollections.observableArrayList(active));
    }
}
