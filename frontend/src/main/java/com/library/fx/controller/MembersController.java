package com.library.fx.controller;

import com.library.fx.model.MemberModel;
import com.library.fx.model.UserSession;
import com.library.fx.service.LibraryApiService;
import com.library.fx.service.SessionManager;
import com.library.fx.util.AlertUtil;
import com.library.fx.util.AsyncTaskUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.HashMap;
import java.util.Map;

public class MembersController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> roleFilter;
    @FXML private Label pageInfoLabel;

    @FXML private TableView<MemberModel> usersTable;
    @FXML private TableColumn<MemberModel, String> colCode;
    @FXML private TableColumn<MemberModel, String> colName;
    @FXML private TableColumn<MemberModel, String> colRole;
    @FXML private TableColumn<MemberModel, String> colEnroll;
    @FXML private TableColumn<MemberModel, String> colDept;
    @FXML private TableColumn<MemberModel, String> colCourse;
    @FXML private TableColumn<MemberModel, String> colEmail;
    @FXML private TableColumn<MemberModel, String> colPhone;
    @FXML private TableColumn<MemberModel, String> colLoans;
    @FXML private TableColumn<MemberModel, String> colFines;
    @FXML private TableColumn<MemberModel, String> colActive;

    private final LibraryApiService api = LibraryApiService.getInstance();
    private int currentPage = 0;
    private int totalPages = 1;

    @FXML
    public void initialize() {
        roleFilter.setItems(FXCollections.observableArrayList("ALL", "STUDENT", "FACULTY", "LIBRARIAN", "ADMIN"));
        roleFilter.setValue("ALL");

        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMembershipCode()));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        colEnroll.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEnrollmentNumber() != null ? c.getValue().getEnrollmentNumber() : "-"));
        colDept.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDepartment() != null ? c.getValue().getDepartment() : "-"));
        colCourse.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCourse() != null ? c.getValue().getCourse() : "-"));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone() != null ? c.getValue().getPhone() : "-"));
        colLoans.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getActiveLoansCount())));
        colFines.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().getUnpaidFinesTotal()));
        colActive.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Active" : "Inactive"));

        usersTable.setPlaceholder(new Label("No students, faculty, or staff found."));
        loadUsers();
    }

    @FXML
    public void handleSearch() {
        currentPage = 0;
        loadUsers();
    }

    @FXML
    public void prevPage() {
        if (currentPage > 0) {
            currentPage--;
            loadUsers();
        }
    }

    @FXML
    public void nextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage++;
            loadUsers();
        }
    }

    private void loadUsers() {
        String role = "ALL".equals(roleFilter.getValue()) ? null : roleFilter.getValue();
        String search = searchField.getText();
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.searchUsers(role, search, currentPage, 12),
                page -> {
                    MainLayoutController.getInstance().setLoading(false);
                    usersTable.setItems(FXCollections.observableArrayList(page.getContent()));
                    totalPages = Math.max(1, page.getTotalPages());
                    pageInfoLabel.setText("Page " + (page.getNumber() + 1) + " of " + totalPages);
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleAddUser() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isAdmin = session != null && session.isAdmin();

        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle("Register Student / Faculty / Staff");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(16));

        TextField name = new TextField();
        TextField fatherName = new TextField();
        TextField enrollment = new TextField();
        ComboBox<String> gender = new ComboBox<>(FXCollections.observableArrayList("Male", "Female", "Other"));
        gender.setValue("Male");
        TextField dept = new TextField("Computer Science");
        TextField course = new TextField("B.Tech");
        TextField year = new TextField("1st Year");
        TextField sem = new TextField("Semester 1");
        TextField email = new TextField();
        PasswordField password = new PasswordField();
        ComboBox<String> role = new ComboBox<>(FXCollections.observableArrayList(
                isAdmin ? new String[]{"STUDENT", "FACULTY", "LIBRARIAN", "ADMIN"} : new String[]{"STUDENT", "FACULTY"}));
        role.setValue("STUDENT");
        TextField phone = new TextField();
        TextField address = new TextField();

        grid.addRow(0, new Label("Role / Type*:"), role, new Label("Gender:"), gender);
        grid.addRow(1, new Label("Full Name*:"), name, new Label("Father's Name:"), fatherName);
        grid.addRow(2, new Label("Enrollment / Roll*:"), enrollment, new Label("Department:"), dept);
        grid.addRow(3, new Label("Course:"), course, new Label("Year / Sem:"), year);
        grid.addRow(4, new Label("Email*:"), email, new Label("Mobile Phone:"), phone);
        grid.addRow(5, new Label("Password (min 8)*:"), password, new Label("Address:"), address);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            Map<String, Object> m = new HashMap<>();
            m.put("fullName", name.getText().trim());
            m.put("fatherName", fatherName.getText().trim());
            m.put("enrollmentNumber", enrollment.getText().trim());
            m.put("gender", gender.getValue());
            m.put("department", dept.getText().trim());
            m.put("course", course.getText().trim());
            m.put("year", year.getText().trim());
            m.put("semester", sem.getText().trim());
            m.put("email", email.getText().trim());
            m.put("password", password.getText());
            m.put("role", role.getValue());
            m.put("phone", phone.getText().trim());
            m.put("address", address.getText().trim());
            return m;
        });

        dialog.showAndWait().ifPresent(payload -> AsyncTaskUtil.run(
                () -> api.createUser(payload),
                created -> {
                    MainLayoutController.getInstance().showSuccess("Registered " + created.getFullName() + " (" + created.getRole() + ")");
                    loadUsers();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        ));
    }

    @FXML
    private void handleEditUser() {
        MemberModel selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showInfo("Select User", "Please select a user to edit.");
            return;
        }
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle("Edit User: " + selected.getFullName());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(16));

        TextField name = new TextField(selected.getFullName());
        TextField fatherName = new TextField(selected.getFatherName() != null ? selected.getFatherName() : "");
        TextField enrollment = new TextField(selected.getEnrollmentNumber() != null ? selected.getEnrollmentNumber() : "");
        TextField dept = new TextField(selected.getDepartment() != null ? selected.getDepartment() : "");
        TextField course = new TextField(selected.getCourse() != null ? selected.getCourse() : "");
        TextField phone = new TextField(selected.getPhone() != null ? selected.getPhone() : "");
        TextField address = new TextField(selected.getAddress() != null ? selected.getAddress() : "");
        CheckBox active = new CheckBox("Account Active");
        active.setSelected(selected.isActive());

        grid.addRow(0, new Label("Full Name*:"), name, new Label("Father's Name:"), fatherName);
        grid.addRow(1, new Label("Enrollment No:"), enrollment, new Label("Department:"), dept);
        grid.addRow(2, new Label("Course:"), course, new Label("Mobile Phone:"), phone);
        grid.addRow(3, new Label("Address:"), address, new Label("Status:"), active);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            Map<String, Object> m = new HashMap<>();
            m.put("fullName", name.getText().trim());
            m.put("fatherName", fatherName.getText().trim());
            m.put("enrollmentNumber", enrollment.getText().trim());
            m.put("department", dept.getText().trim());
            m.put("course", course.getText().trim());
            m.put("phone", phone.getText().trim());
            m.put("address", address.getText().trim());
            m.put("active", active.isSelected());
            return m;
        });

        dialog.showAndWait().ifPresent(payload -> AsyncTaskUtil.run(
                () -> api.updateUser(selected.getId(), payload),
                updated -> {
                    MainLayoutController.getInstance().showSuccess("Updated " + updated.getFullName());
                    loadUsers();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        ));
    }
}
