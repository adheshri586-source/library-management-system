package com.library.fx.controller;

import com.library.fx.model.BookModel;
import com.library.fx.model.ReservationModel;
import com.library.fx.model.UserSession;
import com.library.fx.service.LibraryApiService;
import com.library.fx.service.SessionManager;
import com.library.fx.util.AlertUtil;
import com.library.fx.util.AsyncTaskUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ReservationsController {

    @FXML private ComboBox<BookModel> bookCombo;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button fulfillBtn;

    @FXML private TableView<ReservationModel> reservationsTable;
    @FXML private TableColumn<ReservationModel, String> colBook;
    @FXML private TableColumn<ReservationModel, String> colMember;
    @FXML private TableColumn<ReservationModel, String> colQueue;
    @FXML private TableColumn<ReservationModel, String> colStatus;
    @FXML private TableColumn<ReservationModel, String> colExpires;

    private final LibraryApiService api = LibraryApiService.getInstance();

    @FXML
    public void initialize() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();
        fulfillBtn.setVisible(isStaff);
        fulfillBtn.setManaged(isStaff);

        statusFilter.setItems(FXCollections.observableArrayList("ALL", "PENDING", "READY", "FULFILLED", "CANCELLED"));
        statusFilter.setValue("ALL");

        colBook.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
        colMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colQueue.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getQueuePosition()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colExpires.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getExpiresAt() != null ? c.getValue().getExpiresAt().toString() : "-"));

        bookCombo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(BookModel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle());
            }
        });
        bookCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(BookModel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle());
            }
        });

        reservationsTable.setPlaceholder(new Label("No reservations found."));
        loadBooksDropdown();
        loadReservations();
    }

    private void loadBooksDropdown() {
        AsyncTaskUtil.run(
                () -> api.searchBooks(null, null, false, 0, 100).getContent(),
                books -> bookCombo.setItems(FXCollections.observableArrayList(books)),
                err -> {}
        );
    }

    @FXML
    public void loadReservations() {
        String status = "ALL".equals(statusFilter.getValue()) ? null : statusFilter.getValue();
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.searchReservations(status, searchField.getText(), 0, 25),
                page -> {
                    MainLayoutController.getInstance().setLoading(false);
                    reservationsTable.setItems(FXCollections.observableArrayList(page.getContent()));
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleCreateReservation() {
        BookModel book = bookCombo.getValue();
        if (book == null) {
            AlertUtil.showInfo("Select Book", "Please select a book to reserve.");
            return;
        }
        AsyncTaskUtil.run(
                () -> api.createReservation(book.getId(), null),
                res -> {
                    MainLayoutController.getInstance().showSuccess(
                            "Reservation created for \"" + res.getBookTitle() + "\" (Queue #" + res.getQueuePosition() + ")");
                    loadReservations();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    private void handleFulfill() {
        ReservationModel selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        AsyncTaskUtil.run(
                () -> api.fulfillReservation(selected.getId()),
                res -> {
                    MainLayoutController.getInstance().showSuccess("Reservation fulfilled.");
                    loadReservations();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    private void handleCancel() {
        ReservationModel selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertUtil.confirm("Cancel Reservation", "Cancel reservation for \"" + selected.getBookTitle() + "\"?")) return;
        AsyncTaskUtil.run(
                () -> api.cancelReservation(selected.getId()),
                res -> {
                    MainLayoutController.getInstance().showSuccess("Reservation cancelled.");
                    loadReservations();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }
}
