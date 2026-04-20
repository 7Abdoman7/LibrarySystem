package com.library.controller;

import com.library.data.model.Author;
import com.library.service.AuthorService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class AuthorsController {

    @FXML private TableView<Author>            authorsTable;
    @FXML private TableColumn<Author,String>   colName;
    @FXML private TableColumn<Author,String>   colNationality;
    @FXML private TableColumn<Author,String>   colBio;
    @FXML private TableColumn<Author,Void>     colAuthorActions;

    @FXML private TextField searchField;
    @FXML private VBox      authorForm;
    @FXML private TextField fieldName;
    @FXML private TextField fieldNationality;
    @FXML private TextField fieldBio;

    private AuthorService          authorService;
    private ObservableList<Author> masterList;
    private Author                 editingAuthor;

    public void init(AuthorService authorService) {
        this.authorService = authorService;

        colName.setCellValueFactory(        d -> new SimpleStringProperty(d.getValue().getName()));
        colNationality.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().getNationality()));
        colBio.setCellValueFactory(         d -> new SimpleStringProperty(d.getValue().getBio()));

        addActionsColumn();
        refresh();
    }

    private void addActionsColumn() {
        colAuthorActions.setCellFactory(col -> new TableCell<>() {
            final Button editBtn   = new Button("Edit");
            final Button deleteBtn = new Button("Delete");
            final HBox box = new HBox(6, editBtn, deleteBtn);
            {
                editBtn.getStyleClass().add("btn-primary");
                deleteBtn.getStyleClass().add("btn-danger");
                editBtn.setOnAction(e -> openEditAuthor(
                        getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> {
                    authorService.removeAuthor(
                            getTableView().getItems().get(getIndex()).getId());
                    refresh();
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    @FXML private void openAddAuthor() {
        editingAuthor = null;
        clearForm();
        authorForm.setVisible(true);
        authorForm.setManaged(true);
    }

    private void openEditAuthor(Author a) {
        editingAuthor = a;
        fieldName.setText(a.getName());
        fieldNationality.setText(a.getNationality());
        fieldBio.setText(a.getBio());
        authorForm.setVisible(true);
        authorForm.setManaged(true);
    }

    @FXML private void saveAuthor() {
        if (editingAuthor == null) {
            authorService.addAuthor(
                    fieldName.getText().trim(),
                    fieldBio.getText().trim(),
                    fieldNationality.getText().trim());
        } else {
            editingAuthor.setName(fieldName.getText().trim());
            editingAuthor.setBio(fieldBio.getText().trim());
            editingAuthor.setNationality(fieldNationality.getText().trim());
            authorService.updateAuthor(editingAuthor);
        }
        cancelForm();
        refresh();
    }

    @FXML private void cancelForm() {
        authorForm.setVisible(false);
        authorForm.setManaged(false);
        clearForm();
    }

    @FXML private void onSearch() {
        String kw = searchField.getText().trim();
        authorsTable.setItems(kw.isEmpty() ? masterList
                : FXCollections.observableArrayList(authorService.searchByName(kw)));
    }

    private void refresh() {
        masterList = FXCollections.observableArrayList(authorService.getAllAuthors());
        authorsTable.setItems(masterList);
    }

    private void clearForm() { fieldName.clear(); fieldNationality.clear(); fieldBio.clear(); }
}
