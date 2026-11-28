package com.library.fx.controller;

import com.library.fx.model.FeedbackModel;
import com.library.fx.model.UserSession;
import com.library.fx.service.LibraryApiService;
import com.library.fx.service.SessionManager;
import com.library.fx.util.AlertUtil;
import com.library.fx.util.AsyncTaskUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class FeedbackController {

    // Member submission form
    @FXML private VBox submitCard;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private ComboBox<Integer> ratingCombo;
    @FXML private TextField titleField;
    @FXML private TextArea commentsArea;
    @FXML private Button submitBtn;

    // Filter controls
    @FXML private HBox filterBox;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private TextField searchField;
    @FXML private Label pageInfoLabel;

    // Table
    @FXML private TableView<FeedbackModel> feedbackTable;
    @FXML private TableColumn<FeedbackModel, String> colDate;
    @FXML private TableColumn<FeedbackModel, String> colMember;
    @FXML private TableColumn<FeedbackModel, String> colCategory;
    @FXML private TableColumn<FeedbackModel, String> colTitle;
    @FXML private TableColumn<FeedbackModel, String> colRating;
    @FXML private TableColumn<FeedbackModel, String> colStatus;
    @FXML private TableColumn<FeedbackModel, String> colResponse;

    // Staff response panel
    @FXML private VBox staffActionCard;
    @FXML private Label selectedFeedbackTitleLabel;
    @FXML private Label selectedFeedbackMemberLabel;
    @FXML private Label selectedFeedbackCommentsLabel;
    @FXML private TextArea responseArea;
    @FXML private ComboBox<String> responseStatusCombo;
    @FXML private Button sendResponseBtn;

    private final LibraryApiService api = LibraryApiService.getInstance();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
    private int currentPage = 0;
    private int totalPages = 1;
    private FeedbackModel selectedFeedback;

    @FXML
    public void initialize() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();

        // Populate submission inputs
        categoryCombo.setItems(FXCollections.observableArrayList("GENERAL", "BOOK", "SERVICE", "FACILITY", "SUGGESTION", "OTHER"));
        categoryCombo.setValue("GENERAL");

        ratingCombo.setItems(FXCollections.observableArrayList(5, 4, 3, 2, 1));
        ratingCombo.setValue(5);

        // Populate filter inputs
        statusFilter.setItems(FXCollections.observableArrayList("ALL", "PENDING", "REVIEWED", "RESOLVED"));
        statusFilter.setValue("ALL");

        categoryFilter.setItems(FXCollections.observableArrayList("ALL", "GENERAL", "BOOK", "SERVICE", "FACILITY", "SUGGESTION", "OTHER"));
        categoryFilter.setValue("ALL");

        responseStatusCombo.setItems(FXCollections.observableArrayList("REVIEWED", "RESOLVED"));
        responseStatusCombo.setValue("RESOLVED");

        staffActionCard.setVisible(false);
        staffActionCard.setManaged(false);

        // Hide/Show member or staff columns
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? dateFormatter.format(c.getValue().getCreatedAt()) : "-"));
        colMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        colRating.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRating() + " ★"));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colResponse.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAdminResponse() != null && !c.getValue().getAdminResponse().isBlank()
                        ? c.getValue().getAdminResponse()
                        : "(No response yet)"));

        if (!isStaff) {
            colMember.setVisible(false);
        }

        feedbackTable.setPlaceholder(new Label("No feedback entries found."));

        feedbackTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedFeedback = newVal;
            if (isStaff && newVal != null) {
                staffActionCard.setVisible(true);
                staffActionCard.setManaged(true);
                selectedFeedbackTitleLabel.setText("Feedback: " + newVal.getTitle() + " (" + newVal.getCategory() + ")");
                selectedFeedbackMemberLabel.setText("From: " + newVal.getMemberName() + " (" + newVal.getMemberEmail() + ") | Rating: " + newVal.getRating() + "★");
                selectedFeedbackCommentsLabel.setText("\"" + newVal.getComments() + "\"");
                responseArea.setText(newVal.getAdminResponse() != null ? newVal.getAdminResponse() : "");
            } else if (isStaff) {
                staffActionCard.setVisible(false);
                staffActionCard.setManaged(false);
            }
        });

        loadFeedback();
    }

    @FXML
    public void handleSearch() {
        currentPage = 0;
        loadFeedback();
    }

    @FXML
    public void prevPage() {
        if (currentPage > 0) {
            currentPage--;
            loadFeedback();
        }
    }

    @FXML
    public void nextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage++;
            loadFeedback();
        }
    }

    private void loadFeedback() {
        String status = statusFilter.getValue();
        String category = categoryFilter.getValue();
        String search = searchField.getText();

        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.searchFeedbacks(status, category, search, currentPage, 10),
                page -> {
                    MainLayoutController.getInstance().setLoading(false);
                    feedbackTable.setItems(FXCollections.observableArrayList(page.getContent()));
                    totalPages = Math.max(1, page.getTotalPages());
                    pageInfoLabel.setText("Page " + (page.getNumber() + 1) + " of " + totalPages + " (" + page.getTotalElements() + " total)");
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleSubmitFeedback() {
        String title = titleField.getText() != null ? titleField.getText().trim() : "";
        String comments = commentsArea.getText() != null ? commentsArea.getText().trim() : "";
        String category = categoryCombo.getValue();
        int rating = ratingCombo.getValue() != null ? ratingCombo.getValue() : 5;

        if (title.isEmpty() || comments.isEmpty()) {
            AlertUtil.showInfo("Missing Information", "Please enter both a title and your feedback comments.");
            return;
        }

        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.submitFeedback(category, title, comments, rating),
                saved -> {
                    MainLayoutController.getInstance().setLoading(false);
                    titleField.clear();
                    commentsArea.clear();
                    MainLayoutController.getInstance().showSuccess("Thank you! Your feedback has been submitted.");
                    loadFeedback();
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleSendResponse() {
        if (selectedFeedback == null) {
            AlertUtil.showInfo("Select Feedback", "Please select a feedback entry to respond to.");
            return;
        }
        String resp = responseArea.getText() != null ? responseArea.getText().trim() : "";
        if (resp.isEmpty()) {
            AlertUtil.showInfo("Response Required", "Please enter a response message.");
            return;
        }

        String targetStatus = responseStatusCombo.getValue();
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.respondFeedback(selectedFeedback.getId(), resp, targetStatus),
                updated -> {
                    MainLayoutController.getInstance().setLoading(false);
                    responseArea.clear();
                    staffActionCard.setVisible(false);
                    staffActionCard.setManaged(false);
                    MainLayoutController.getInstance().showSuccess("Response submitted successfully!");
                    loadFeedback();
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }
}
