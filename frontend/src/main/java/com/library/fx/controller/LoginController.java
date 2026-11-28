package com.library.fx.controller;

import com.library.fx.service.LibraryApiService;
import com.library.fx.util.AsyncTaskUtil;
import com.library.fx.util.SceneNavigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

public class LoginController {

    @FXML private TabPane authTabs;
    @FXML private Tab tabSignIn;
    @FXML private Tab tabRegister;

    // Login fields
    @FXML private TextField loginEmailField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Button loginButton;

    // Student & Faculty Registration fields
    @FXML private ComboBox<String> regUserTypeCombo;
    @FXML private ComboBox<String> regGenderCombo;
    @FXML private TextField regFullNameField;
    @FXML private TextField regFatherNameField;
    @FXML private TextField regEnrollmentField;
    @FXML private ComboBox<String> regCourseCombo;
    @FXML private ComboBox<String> regDepartmentCombo;
    @FXML private ComboBox<String> regYearCombo;
    @FXML private ComboBox<String> regSemesterCombo;
    @FXML private ComboBox<String> regStateCombo;
    @FXML private TextField regAddressField;
    @FXML private TextField regDistrictField;
    @FXML private TextField regAadhaarField;
    @FXML private TextField regPhoneField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regConfirmPasswordField;
    @FXML private CheckBox regAgreeCheck;
    @FXML private Button registerButton;

    // Status feedback
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;
    @FXML private VBox rootBox;

    private final LibraryApiService api = LibraryApiService.getInstance();

    @FXML
    public void initialize() {
        loadingIndicator.setVisible(false);
        statusLabel.setVisible(false);

        // Populate dropdowns
        regUserTypeCombo.setItems(FXCollections.observableArrayList("STUDENT", "FACULTY"));
        regUserTypeCombo.setValue("STUDENT");

        regGenderCombo.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
        regGenderCombo.setValue("Male");

        regCourseCombo.setItems(FXCollections.observableArrayList(
                "B.Tech", "M.Tech", "BCA", "MCA", "B.Sc", "M.Sc", "BBA", "MBA", "Ph.D", "Diploma"
        ));
        regCourseCombo.setValue("B.Tech");

        regDepartmentCombo.setItems(FXCollections.observableArrayList(
                "Computer Science", "Information Technology", "Management", "Physics",
                "Chemistry", "Mathematics", "Bio-Technology", "Humanities", "Law", "Other"
        ));
        regDepartmentCombo.setValue("Computer Science");

        regYearCombo.setItems(FXCollections.observableArrayList(
                "1st Year", "2nd Year", "3rd Year", "4th Year", "5th Year"
        ));
        regYearCombo.setValue("1st Year");

        regSemesterCombo.setItems(FXCollections.observableArrayList(
                "Semester 1", "Semester 2", "Semester 3", "Semester 4",
                "Semester 5", "Semester 6", "Semester 7", "Semester 8"
        ));
        regSemesterCombo.setValue("Semester 1");

        regStateCombo.setItems(FXCollections.observableArrayList(
                "Uttar Pradesh", "Delhi", "Bihar", "Punjab", "Haryana",
                "Rajasthan", "Madhya Pradesh", "Maharashtra", "Karnataka", "West Bengal", "Other"
        ));
        regStateCombo.setValue("Uttar Pradesh");
    }

    @FXML
    private void handleLogin() {
        String email = loginEmailField.getText() != null ? loginEmailField.getText().trim() : "";
        String pass = loginPasswordField.getText() != null ? loginPasswordField.getText() : "";
        if (email.isEmpty() || pass.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }
        setLoading(true);
        AsyncTaskUtil.run(
                () -> api.login(email, pass),
                session -> {
                    setLoading(false);
                    SceneNavigator.showMainLayout();
                },
                err -> {
                    setLoading(false);
                    showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleRegister() {
        String fullName = regFullNameField.getText() != null ? regFullNameField.getText().trim() : "";
        String email = regEmailField.getText() != null ? regEmailField.getText().trim() : "";
        String pass = regPasswordField.getText() != null ? regPasswordField.getText() : "";
        String confirmPass = regConfirmPasswordField.getText() != null ? regConfirmPasswordField.getText() : "";

        if (fullName.isEmpty()) {
            showError("Full name is required.");
            return;
        }
        if (email.isEmpty() || !email.contains("@")) {
            showError("A valid university email is required.");
            return;
        }
        if (pass.length() < 8) {
            showError("Password must be at least 8 characters long.");
            return;
        }
        if (!pass.equals(confirmPass)) {
            showError("Passwords do not match.");
            return;
        }
        if (!regAgreeCheck.isSelected()) {
            showError("Please agree to the verification checkbox to continue.");
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("fullName", fullName);
        payload.put("fatherName", regFatherNameField.getText() != null ? regFatherNameField.getText().trim() : "");
        payload.put("enrollmentNumber", regEnrollmentField.getText() != null ? regEnrollmentField.getText().trim() : "");
        payload.put("gender", regGenderCombo.getValue());
        payload.put("department", regDepartmentCombo.getValue());
        payload.put("course", regCourseCombo.getValue());
        payload.put("year", regYearCombo.getValue());
        payload.put("semester", regSemesterCombo.getValue());
        payload.put("address", regAddressField.getText() != null ? regAddressField.getText().trim() : "");
        payload.put("district", regDistrictField.getText() != null ? regDistrictField.getText().trim() : "");
        payload.put("state", regStateCombo.getValue());
        payload.put("aadhaarId", regAadhaarField.getText() != null ? regAadhaarField.getText().trim() : "");
        payload.put("phone", regPhoneField.getText() != null ? regPhoneField.getText().trim() : "");
        payload.put("email", email);
        payload.put("password", pass);
        payload.put("role", regUserTypeCombo.getValue());

        setLoading(true);
        AsyncTaskUtil.run(
                () -> api.register(payload),
                session -> {
                    setLoading(false);
                    SceneNavigator.showMainLayout();
                },
                err -> {
                    setLoading(false);
                    showError(err.getMessage());
                }
        );
    }

    @FXML
    private void switchToSignIn() {
        authTabs.getSelectionModel().select(tabSignIn);
    }

    @FXML
    private void fillAdminDemo() {
        loginEmailField.setText("admin@library.com");
        loginPasswordField.setText("admin123");
    }

    @FXML
    private void fillLibrarianDemo() {
        loginEmailField.setText("librarian@library.com");
        loginPasswordField.setText("librarian123");
    }

    @FXML
    private void fillStudentDemo() {
        loginEmailField.setText("student@library.com");
        loginPasswordField.setText("student123");
    }

    @FXML
    private void fillFacultyDemo() {
        loginEmailField.setText("faculty@library.com");
        loginPasswordField.setText("faculty123");
    }

    private void setLoading(boolean loading) {
        loadingIndicator.setVisible(loading);
        loginButton.setDisable(loading);
        registerButton.setDisable(loading);
        if (loading) statusLabel.setVisible(false);
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.getStyleClass().setAll("status-banner-err");
        statusLabel.setVisible(true);
    }
}
