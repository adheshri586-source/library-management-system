package com.library.fx.controller;

import com.library.fx.model.BookCopyModel;
import com.library.fx.model.BookModel;
import com.library.fx.model.UserSession;
import com.library.fx.service.LibraryApiService;
import com.library.fx.service.SessionManager;
import com.library.fx.util.AlertUtil;
import com.library.fx.util.AsyncTaskUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class BookDetailsController {

    @FXML private Label titleLabel;
    @FXML private Label metaLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label availabilityLabel;
    @FXML private TextField newBarcodeField;
    @FXML private TextField newConditionField;
    @FXML private Button addCopyBtn;

    @FXML private TableView<BookCopyModel> copiesTable;
    @FXML private TableColumn<BookCopyModel, String> colBarcode;
    @FXML private TableColumn<BookCopyModel, String> colStatus;
    @FXML private TableColumn<BookCopyModel, String> colCondition;

    private final LibraryApiService api = LibraryApiService.getInstance();
    private Long currentBookId;

    @FXML
    public void initialize() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();
        newBarcodeField.setVisible(isStaff);
        newBarcodeField.setManaged(isStaff);
        newConditionField.setVisible(isStaff);
        newConditionField.setManaged(isStaff);
        addCopyBtn.setVisible(isStaff);
        addCopyBtn.setManaged(isStaff);

        colBarcode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBarcode()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colCondition.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getConditionNotes()));
        copiesTable.setPlaceholder(new Label("No copies registered for this title."));
    }

    public void loadBook(Long bookId) {
        this.currentBookId = bookId;
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.getBook(bookId),
                book -> {
                    MainLayoutController.getInstance().setLoading(false);
                    renderBook(book);
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    private void renderBook(BookModel b) {
        titleLabel.setText(b.getTitle());
        metaLabel.setText(String.format("By %s  |  ISBN: %s  |  Category: %s  |  Shelf: %s",
                b.getAuthor(), b.getIsbn(), b.getCategoryName(), b.getShelfLocation()));
        descriptionLabel.setText(b.getDescription() != null && !b.getDescription().isBlank()
                ? b.getDescription() : "No description available.");
        availabilityLabel.setText(b.getAvailableCopies() + " of " + b.getTotalCopies() + " copies available");
        copiesTable.setItems(FXCollections.observableArrayList(b.getCopies()));
    }

    @FXML
    private void handleReserveBook() {
        if (currentBookId == null) return;
        AsyncTaskUtil.run(
                () -> api.createReservation(currentBookId, null),
                res -> MainLayoutController.getInstance().showSuccess(
                        "Reservation placed! Queue position #" + res.getQueuePosition()),
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    private void handleAddCopy() {
        String barcode = newBarcodeField.getText() != null ? newBarcodeField.getText().trim() : "";
        if (barcode.isEmpty()) {
            AlertUtil.showInfo("Barcode Required", "Please enter a unique barcode for the new copy.");
            return;
        }
        AsyncTaskUtil.run(
                () -> api.addBookCopy(currentBookId, barcode, newConditionField.getText()),
                copy -> {
                    newBarcodeField.clear();
                    newConditionField.clear();
                    MainLayoutController.getInstance().showSuccess("Added copy " + copy.getBarcode());
                    loadBook(currentBookId);
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    private void handleBack() {
        MainLayoutController.getInstance().showCatalogue();
    }
}
