package com.library.controller;

import com.library.data.model.Loan.LoanStatus;
import com.library.dto.BookDTO;
import com.library.dto.LoanDTO;
import com.library.data.model.User;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.UserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoansController {

    @FXML private TableView<LoanDTO>            loansTable;
    @FXML private TableColumn<LoanDTO,String>   colUser;
    @FXML private TableColumn<LoanDTO,String>   colBook;
    @FXML private TableColumn<LoanDTO,String>   colBorrow;
    @FXML private TableColumn<LoanDTO,String>   colDue;
    @FXML private TableColumn<LoanDTO,String>   colReturn;
    @FXML private TableColumn<LoanDTO,String>   colLoanStatus;
    @FXML private TableColumn<LoanDTO,Void>     colAction;

    @FXML private VBox                          loanForm;
    @FXML private ComboBox<User>                userCombo;
    @FXML private ComboBox<BookDTO>             bookCombo;

    @FXML private Button btnAll;
    @FXML private Button btnActive;
    @FXML private Button btnOverdue;
    @FXML private Button btnReturned;

    private LoanService    loanService;
    private BookService    bookService;
    private UserService    userService;
    private ObservableList<LoanDTO> masterList;
    private Button activeFilter;
    private LoanStatus activeStatusFilter;

    public void init(LoanService loanService, BookService bookService, UserService userService) {
        this.loanService = loanService;
        this.bookService = bookService;
        this.userService = userService;
        activeFilter = btnAll;
        activeStatusFilter = null;

        colUser.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getUserName()));
        colBook.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getBookTitle()));
        colBorrow.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getBorrowDate() != null ? d.getValue().getBorrowDate().toString() : ""));
        colDue.setCellValueFactory(   d -> new SimpleStringProperty(
                d.getValue().getDueDate() != null ? d.getValue().getDueDate().toString() : ""));
        colReturn.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getReturnDate() != null ? d.getValue().getReturnDate().toString() : "—"));
        colLoanStatus.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().name() : ""));

        addReturnColumn();

        // Populate combos
        userCombo.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
        userCombo.setConverter(new javafx.util.StringConverter<>() {
            public String toString(User u)  { return u != null ? u.getName() : ""; }
            public User fromString(String s){ return null; }
        });
        bookCombo.setItems(FXCollections.observableArrayList(bookService.getAllBooks()));
        bookCombo.setConverter(new javafx.util.StringConverter<>() {
            public String toString(BookDTO b) { return b != null ? b.getTitle() : ""; }
            public BookDTO fromString(String s){ return null; }
        });

        refresh();
    }

    private void addReturnColumn() {
        colAction.setCellFactory(col -> new TableCell<>() {
            final Button returnBtn = new Button("Return");
            { returnBtn.getStyleClass().add("btn-primary");
              returnBtn.setOnAction(e -> {
                  LoanDTO loan = getTableView().getItems().get(getIndex());
                  if (loan.getStatus() == LoanStatus.ACTIVE ||
                      loan.getStatus() == LoanStatus.OVERDUE) {
                      loanService.returnBook(loan.getId());
                      refresh();
                  }
              });
            }
            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                LoanDTO loan = getTableView().getItems().get(getIndex());
                setGraphic((loan.getStatus() == LoanStatus.ACTIVE ||
                            loan.getStatus() == LoanStatus.OVERDUE) ? returnBtn : null);
            }
        });
    }

    @FXML private void openNewLoan() {
        loanForm.setVisible(true);
        loanForm.setManaged(true);
    }

    @FXML private void submitLoan() {
        User    user = userCombo.getValue();
        BookDTO book = bookCombo.getValue();
        if (user == null || book == null) return;
        try {
            loanService.borrowBook(user.getId(), book.getId());
            cancelLoanForm();
            refresh();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    @FXML private void cancelLoanForm() {
        loanForm.setVisible(false);
        loanForm.setManaged(false);
        userCombo.setValue(null);
        bookCombo.setValue(null);
    }

    @FXML private void filterAll()      { setFilter(btnAll,      null); }
    @FXML private void filterActive()   { setFilter(btnActive,   LoanStatus.ACTIVE); }
    @FXML private void filterOverdue()  { setFilter(btnOverdue,  LoanStatus.OVERDUE); }
    @FXML private void filterReturned() { setFilter(btnReturned, LoanStatus.RETURNED); }

    private void setFilter(Button btn, LoanStatus status) {
        if (activeFilter != null) activeFilter.getStyleClass().remove("active");
        btn.getStyleClass().add("active");
        activeFilter = btn;
        activeStatusFilter = status;
        if (activeStatusFilter == null) {
            loansTable.setItems(masterList);
        } else {
            loansTable.setItems(masterList.filtered(l -> l.getStatus() == activeStatusFilter));
        }
    }

    private void refresh() {
        masterList = FXCollections.observableArrayList(loanService.getAllLoans());
        loansTable.setItems(masterList);
        userCombo.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
        bookCombo.setItems(FXCollections.observableArrayList(
                bookService.getAllBooks().stream()
                        .filter(book -> book.getAvailableCopies() > 0)
                        .toList()));
        setFilter(activeFilter == null ? btnAll : activeFilter, activeStatusFilter);
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setHeaderText("Unable to create loan");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
