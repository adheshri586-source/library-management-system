package com.library.fx.controller;

import com.library.fx.model.FineModel;
import com.library.fx.model.MemberModel;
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

import java.math.BigDecimal;

public class FinesController {

    @FXML private HBox createFineBox;
    @FXML private ComboBox<MemberModel> memberCombo;
    @FXML private TextField amountField;
    @FXML private TextField reasonField;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button payBtn;
    @FXML private Button waiveBtn;

    @FXML private TableView<FineModel> finesTable;
    @FXML private TableColumn<FineModel, String> colMember;
    @FXML private TableColumn<FineModel, String> colBook;
    @FXML private TableColumn<FineModel, String> colAmount;
    @FXML private TableColumn<FineModel, String> colReason;
    @FXML private TableColumn<FineModel, String> colIssued;
    @FXML private TableColumn<FineModel, String> colStatus;

    private final LibraryApiService api = LibraryApiService.getInstance();

    @FXML
    public void initialize() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();
        createFineBox.setVisible(isStaff);
        createFineBox.setManaged(isStaff);
        payBtn.setVisible(isStaff);
        payBtn.setManaged(isStaff);
        waiveBtn.setVisible(isStaff);
        waiveBtn.setManaged(isStaff);

        statusFilter.setItems(FXCollections.observableArrayList("ALL", "UNPAID", "PAID", "WAIVED"));
        statusFilter.setValue("ALL");

        colMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colBook.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
        colAmount.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().getAmount()));
        colReason.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReason()));
        colIssued.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIssuedDate())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        finesTable.setPlaceholder(new Label("No fines recorded."));
        if (isStaff) loadMembers();
        loadFines();
    }

    private void loadMembers() {
        AsyncTaskUtil.run(
                () -> api.searchUsers("MEMBER", null, 0, 100).getContent(),
                list -> memberCombo.setItems(FXCollections.observableArrayList(list)),
                err -> {}
        );
    }

    @FXML
    public void loadFines() {
        String status = "ALL".equals(statusFilter.getValue()) ? null : statusFilter.getValue();
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.searchFines(status, searchField.getText(), 0, 25),
                page -> {
                    MainLayoutController.getInstance().setLoading(false);
                    finesTable.setItems(FXCollections.observableArrayList(page.getContent()));
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleCreateFine() {
        MemberModel member = memberCombo.getValue();
        if (member == null || amountField.getText().isBlank() || reasonField.getText().isBlank()) {
            AlertUtil.showInfo("Validation", "Member, amount, and reason are required.");
            return;
        }
        try {
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            AsyncTaskUtil.run(
                    () -> api.createFine(member.getId(), null, amount, reasonField.getText().trim()),
                    fine -> {
                        amountField.clear();
                        reasonField.clear();
                        MainLayoutController.getInstance().showSuccess("Recorded fine of $" + fine.getAmount());
                        loadFines();
                    },
                    err -> MainLayoutController.getInstance().showError(err.getMessage())
            );
        } catch (NumberFormatException e) {
            AlertUtil.showError("Invalid Amount", "Please enter a valid numeric fine amount.");
        }
    }

    @FXML
    private void handlePayFine() {
        FineModel selected = finesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        AsyncTaskUtil.run(
                () -> api.payFine(selected.getId()),
                fine -> {
                    MainLayoutController.getInstance().showSuccess("Fine marked as PAID.");
                    loadFines();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    private void handleWaiveFine() {
        FineModel selected = finesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertUtil.confirm("Waive Fine", "Waive fine of $" + selected.getAmount() + " for " + selected.getMemberName() + "?")) return;
        AsyncTaskUtil.run(
                () -> api.waiveFine(selected.getId()),
                fine -> {
                    MainLayoutController.getInstance().showSuccess("Fine WAIVED.");
                    loadFines();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }
}
