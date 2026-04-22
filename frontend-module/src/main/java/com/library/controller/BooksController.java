package com.library.controller;

import com.library.data.model.Book;
import com.library.dto.BookDTO;
import com.library.exception.InvalidBookInventoryException;
import com.library.service.BookService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.UUID;

public class BooksController {

    @FXML private TableView<BookDTO>           booksTable;
    @FXML private TableColumn<BookDTO,String>  colIsbn;
    @FXML private TableColumn<BookDTO,String>  colTitle;
    @FXML private TableColumn<BookDTO,String>  colAuthor;
    @FXML private TableColumn<BookDTO,String>  colGenre;
    @FXML private TableColumn<BookDTO,Number>  colYear;
    @FXML private TableColumn<BookDTO,Number>  colCopies;
    @FXML private TableColumn<BookDTO,Void>    colActions;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreFilter;

    // Form fields
    @FXML private VBox     bookForm;
    @FXML private TextField fieldTitle;
    @FXML private TextField fieldIsbn;
    @FXML private TextField fieldGenre;
    @FXML private TextField fieldYear;
    @FXML private TextField fieldCopies;

    private BookService bookService;
    private ObservableList<BookDTO> masterList;
    private BookDTO editingBook = null;

    public void init(BookService bookService) {
        this.bookService = bookService;

        colIsbn.setCellValueFactory(  d -> new SimpleStringProperty(d.getValue().getIsbn()));
        colTitle.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().getTitle()));
        colAuthor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAuthorName()));
        colGenre.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().getGenre()));
        colYear.setCellValueFactory(  d -> new SimpleIntegerProperty(d.getValue().getPublishedYear()));
        colCopies.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getAvailableCopies()));

        addActionsColumn();
        refresh();
    }

    private void addActionsColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button editBtn   = new Button("Edit");
            final Button deleteBtn = new Button("Delete");
            final HBox   box       = new HBox(6, editBtn, deleteBtn);

            {
                editBtn.getStyleClass().add("btn-primary");
                deleteBtn.getStyleClass().add("btn-danger");
                editBtn.setOnAction(e -> {
                    BookDTO item = getTableView().getItems().get(getIndex());
                    openEditBook(item);
                });
                deleteBtn.setOnAction(e -> {
                    BookDTO item = getTableView().getItems().get(getIndex());
                    bookService.removeBook(item.getId());
                    refresh();
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    @FXML private void openAddBook() {
        editingBook = null;
        clearForm();
        bookForm.setVisible(true);
        bookForm.setManaged(true);
    }

    private void openEditBook(BookDTO book) {
        editingBook = book;
        fieldTitle.setText(book.getTitle());
        fieldIsbn.setText(book.getIsbn());
        fieldGenre.setText(book.getGenre());
        fieldYear.setText(String.valueOf(book.getPublishedYear()));
        fieldCopies.setText(String.valueOf(book.getTotalCopies()));
        bookForm.setVisible(true);
        bookForm.setManaged(true);
    }

    @FXML private void saveBook() {
        try {
            int year   = Integer.parseInt(fieldYear.getText().trim());
            int copies = Integer.parseInt(fieldCopies.getText().trim());
            if (editingBook == null) {
                Book b = Book.builder()
                        .id(UUID.randomUUID().toString())
                        .isbn(fieldIsbn.getText().trim())
                        .title(fieldTitle.getText().trim())
                        .genre(fieldGenre.getText().trim())
                        .publishedYear(year)
                        .totalCopies(copies)
                        .availableCopies(copies)
                        .build();
                bookService.addBook(b);
            } else {
                int borrowedCopies = editingBook.getTotalCopies() - editingBook.getAvailableCopies();
                if (copies < borrowedCopies) {
                    throw new InvalidBookInventoryException(editingBook.getId(), borrowedCopies, copies);
                }
                Book b = Book.builder()
                        .id(editingBook.getId())
                        .isbn(fieldIsbn.getText().trim())
                        .title(fieldTitle.getText().trim())
                        .authorId(editingBook.getAuthorId())
                        .genre(fieldGenre.getText().trim())
                        .publishedYear(year)
                        .totalCopies(copies)
                        .availableCopies(copies - borrowedCopies)
                        .build();
                bookService.updateBook(b);
            }
            cancelForm();
            refresh();
        } catch (NumberFormatException ex) {
            showError("Published year and total copies must be valid numbers.");
        } catch (InvalidBookInventoryException ex) {
            showError(ex.getMessage());
        }
    }

    @FXML private void cancelForm() {
        bookForm.setVisible(false);
        bookForm.setManaged(false);
        clearForm();
    }

    @FXML private void onSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) {
            booksTable.setItems(masterList);
        } else {
            booksTable.setItems(FXCollections.observableArrayList(
                    bookService.searchByTitle(kw)));
        }
    }

    @FXML private void onFilterGenre() {
        String selected = genreFilter.getValue();
        if (selected == null || selected.isBlank()) {
            booksTable.setItems(masterList);
        } else {
            booksTable.setItems(masterList.filtered(
                    b -> selected.equalsIgnoreCase(b.getGenre())));
        }
    }

    private void refresh() {
        masterList = FXCollections.observableArrayList(bookService.getAllBooks());
        booksTable.setItems(masterList);
        // Populate genre filter
        ObservableList<String> genres = masterList.stream()
                .map(BookDTO::getGenre)
                .distinct()
                .collect(FXCollections::observableArrayList,
                        ObservableList::add, ObservableList::addAll);
        genreFilter.setItems(genres);
    }

    private void clearForm() {
        fieldTitle.clear(); fieldIsbn.clear();
        fieldGenre.clear(); fieldYear.clear(); fieldCopies.clear();
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setHeaderText("Unable to save book");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
