package com.library.fx.controller;

import com.library.fx.model.DashboardSummaryModel;
import com.library.fx.model.LoanModel;
import com.library.fx.service.LibraryApiService;
import com.library.fx.util.AsyncTaskUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class DashboardController {

    @FXML private Label totalBooksLabel;
    @FXML private Label availableCopiesLabel;
    @FXML private Label totalMembersLabel;
    @FXML private Label activeLoansLabel;
    @FXML private Label overdueLoansLabel;
    @FXML private Label pendingResLabel;
    @FXML private Label unpaidFinesLabel;
    @FXML private Label collectedFinesLabel;

    @FXML private TableView<LoanModel> recentLoansTable;
    @FXML private TableColumn<LoanModel, String> colBook;
    @FXML private TableColumn<LoanModel, String> colMember;
    @FXML private TableColumn<LoanModel, String> colIssueDate;
    @FXML private TableColumn<LoanModel, String> colDueDate;
    @FXML private TableColumn<LoanModel, String> colStatus;

    private final LibraryApiService api = LibraryApiService.getInstance();

    @FXML
    public void initialize() {
        colBook.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
        colMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colIssueDate.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIssueDate())));
        colDueDate.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDueDate())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        recentLoansTable.setPlaceholder(new Label("No recent borrowing activity yet."));
        loadData();
    }

    @FXML
    public void loadData() {
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> {
                    DashboardSummaryModel summary = api.getDashboardSummary();
                    var loans = api.searchLoans(null, null, 0, 8);
                    return new Object[]{summary, loans.getContent()};
                },
                res -> {
                    MainLayoutController.getInstance().setLoading(false);
                    DashboardSummaryModel s = (DashboardSummaryModel) res[0];
                    @SuppressWarnings("unchecked")
                    var loans = (java.util.List<LoanModel>) res[1];

                    totalBooksLabel.setText(String.valueOf(s.getTotalBooks()));
                    availableCopiesLabel.setText(s.getAvailableCopies() + " / " + s.getTotalCopies());
                    totalMembersLabel.setText(String.valueOf(s.getTotalMembers()));
                    activeLoansLabel.setText(String.valueOf(s.getActiveLoans()));
                    overdueLoansLabel.setText(String.valueOf(s.getOverdueLoans()));
                    pendingResLabel.setText(String.valueOf(s.getPendingReservations()));
                    unpaidFinesLabel.setText("$" + s.getUnpaidFinesTotal());
                    collectedFinesLabel.setText("$" + s.getCollectedFinesTotal());

                    recentLoansTable.setItems(FXCollections.observableArrayList(loans));
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML private void goCatalogue() { MainLayoutController.getInstance().showCatalogue(); }
    @FXML private void goCirculation() { MainLayoutController.getInstance().showCirculation(); }
}
