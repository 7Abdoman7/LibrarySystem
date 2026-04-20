package com.library.controller;

import com.library.data.model.User;
import com.library.data.model.User.UserRole;
import com.library.service.UserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class UsersController {

    @FXML private TableView<User>            usersTable;
    @FXML private TableColumn<User,String>   colUserName;
    @FXML private TableColumn<User,String>   colEmail;
    @FXML private TableColumn<User,String>   colPhone;
    @FXML private TableColumn<User,String>   colRole;
    @FXML private TableColumn<User,String>   colRegDate;
    @FXML private TableColumn<User,Void>     colUserActions;

    @FXML private VBox              userForm;
    @FXML private TextField         fieldUserName;
    @FXML private TextField         fieldEmail;
    @FXML private TextField         fieldPhone;
    @FXML private ComboBox<UserRole> roleCombo;

    private UserService          userService;
    private ObservableList<User> masterList;

    public void init(UserService userService) {
        this.userService = userService;

        colUserName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colEmail.setCellValueFactory(   d -> new SimpleStringProperty(d.getValue().getEmail()));
        colPhone.setCellValueFactory(   d -> new SimpleStringProperty(d.getValue().getPhone()));
        colRole.setCellValueFactory(    d -> new SimpleStringProperty(
                d.getValue().getRole() != null ? d.getValue().getRole().name() : ""));
        colRegDate.setCellValueFactory( d -> new SimpleStringProperty(
                d.getValue().getRegisteredAt() != null ? d.getValue().getRegisteredAt().toString() : ""));

        addActionsColumn();

        roleCombo.setItems(FXCollections.observableArrayList(UserRole.values()));
        roleCombo.setValue(UserRole.MEMBER);

        refresh();
    }

    private void addActionsColumn() {
        colUserActions.setCellFactory(col -> new TableCell<>() {
            final Button deleteBtn = new Button("Remove");
            { deleteBtn.getStyleClass().add("btn-danger");
              deleteBtn.setOnAction(e -> {
                  userService.removeUser(getTableView().getItems().get(getIndex()).getId());
                  refresh();
              });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
    }

    @FXML private void openAddUser() {
        clearForm();
        userForm.setVisible(true);
        userForm.setManaged(true);
    }

    @FXML private void saveUser() {
        userService.registerUser(
                fieldUserName.getText().trim(),
                fieldEmail.getText().trim(),
                fieldPhone.getText().trim(),
                roleCombo.getValue());
        cancelForm();
        refresh();
    }

    @FXML private void cancelForm() {
        userForm.setVisible(false);
        userForm.setManaged(false);
        clearForm();
    }

    private void refresh() {
        masterList = FXCollections.observableArrayList(userService.getAllUsers());
        usersTable.setItems(masterList);
    }

    private void clearForm() {
        fieldUserName.clear(); fieldEmail.clear(); fieldPhone.clear();
        roleCombo.setValue(UserRole.MEMBER);
    }
}
