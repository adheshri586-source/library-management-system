package com.library.fx.controller;

import com.library.fx.LibraryApp;
import com.library.fx.model.UserSession;
import com.library.fx.service.SessionManager;
import com.library.fx.util.AlertUtil;
import com.library.fx.util.SceneNavigator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class MainLayoutController {

    private static MainLayoutController instance;

    @FXML private Label pageTitleLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleBadge;
    @FXML private Label feedbackLabel;
    @FXML private ProgressIndicator globalSpinner;
    @FXML private StackPane contentArea;

    @FXML private Button navDashboard;
    @FXML private Button navCatalogue;
    @FXML private Button navMembers;
    @FXML private Button navCirculation;
    @FXML private Button navReservations;
    @FXML private Button navFines;
    @FXML private Button navFeedback;
    @FXML private Button navReports;
    @FXML private Button navSettings;

    private List<Button> navButtons;

    public static MainLayoutController getInstance() {
        return instance;
    }

    @FXML
    public void initialize() {
        instance = this;
        navButtons = List.of(navDashboard, navCatalogue, navMembers, navCirculation,
                navReservations, navFines, navFeedback, navReports, navSettings);

        UserSession session = SessionManager.getInstance().getCurrentSession();
        if (session != null) {
            userNameLabel.setText(session.getFullName());
            userRoleBadge.setText(session.getRole());

            boolean isStaff = session.isStaff();
            navMembers.setVisible(isStaff);
            navMembers.setManaged(isStaff);
            navReports.setVisible(isStaff);
            navReports.setManaged(isStaff);

            if (session.isMember()) {
                navCirculation.setText("My Loans");
                navReservations.setText("My Reservations");
                navFines.setText("My Fines");
                navFeedback.setText("My Feedback");
                navSettings.setText("My Profile");
            }
        }

        globalSpinner.setVisible(false);
        feedbackLabel.setVisible(false);
        showDashboard();
    }

    @FXML public void showDashboard() { loadView("/fxml/dashboard.fxml", "Dashboard", navDashboard); }
    @FXML public void showCatalogue() { loadView("/fxml/catalogue.fxml", "Book Catalogue", navCatalogue); }
    @FXML public void showMembers() { loadView("/fxml/members.fxml", "Students & Faculty", navMembers); }
    @FXML public void showCirculation() { loadView("/fxml/circulation.fxml", "Circulation & Loans", navCirculation); }
    @FXML public void showReservations() { loadView("/fxml/reservations.fxml", "Reservations & Holds", navReservations); }
    @FXML public void showFines() { loadView("/fxml/fines.fxml", "Fines & Payments", navFines); }
    @FXML public void showFeedback() { loadView("/fxml/feedback.fxml", "Feedback & Reviews", navFeedback); }
    @FXML public void showReports() { loadView("/fxml/reports.fxml", "Reports & Analytics", navReports); }
    @FXML public void showSettings() { loadView("/fxml/settings.fxml", "Settings & Profile", navSettings); }

    public void openBookDetails(Long bookId) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(LibraryApp.class.getResource("/fxml/book_details.fxml")));
            Node view = loader.load();
            BookDetailsController controller = loader.getController();
            controller.loadBook(bookId);
            pageTitleLabel.setText("Book Details");
            setActiveNav(navCatalogue);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            AlertUtil.showError("Error", "Failed to open book details: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clear();
        SceneNavigator.showLogin();
    }

    public void setLoading(boolean loading) {
        globalSpinner.setVisible(loading);
    }

    public void showSuccess(String msg) {
        feedbackLabel.setText(msg);
        feedbackLabel.getStyleClass().setAll("status-banner-ok");
        feedbackLabel.setVisible(true);
    }

    public void showError(String msg) {
        feedbackLabel.setText(msg);
        feedbackLabel.getStyleClass().setAll("status-banner-err");
        feedbackLabel.setVisible(true);
    }

    public void clearFeedback() {
        feedbackLabel.setVisible(false);
    }

    private void loadView(String fxmlPath, String title, Button activeBtn) {
        try {
            clearFeedback();
            Node view = FXMLLoader.load(Objects.requireNonNull(LibraryApp.class.getResource(fxmlPath)));
            pageTitleLabel.setText(title);
            setActiveNav(activeBtn);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            AlertUtil.showError("Load Error", "Unable to load " + title + ": " + e.getMessage());
        }
    }

    private void setActiveNav(Button active) {
        for (Button b : navButtons) {
            b.getStyleClass().remove("nav-btn-active");
            if (b == active) {
                b.getStyleClass().add("nav-btn-active");
            }
        }
    }
}
