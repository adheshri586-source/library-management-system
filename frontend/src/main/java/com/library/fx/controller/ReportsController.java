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

public class ReportsController {

    @FXML private Label summaryBannerLabel;
    @FXML private TableView<LoanModel> overdueTable;
    @FXML private TableColumn<LoanModel, String> colOverBook;
    @FXML private TableColumn<LoanModel, String> colOverMember;
    @FXML private TableColumn<LoanModel, String> colOverDueDate;
    @FXML private TableColumn<LoanModel, String> colOverDays;

    @FXML private TableView<LoanModel> activityTable;
    @FXML private TableColumn<LoanModel, String> colActBook;
    @FXML private TableColumn<LoanModel, String> colActMember;
    @FXML private TableColumn<LoanModel, String> colActIssued;
    @FXML private TableColumn<LoanModel, String> colActStatus;

    private final LibraryApiService api = LibraryApiService.getInstance();

    @FXML
    public void initialize() {
        colOverBook.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
        colOverMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colOverDueDate.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDueDate())));
        colOverDays.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOverdueDays() + " days"));

        colActBook.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
        colActMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colActIssued.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIssueDate())));
        colActStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        overdueTable.setPlaceholder(new Label("No overdue books! Everything is on time."));
        activityTable.setPlaceholder(new Label("No borrowing activity recorded yet."));
        loadReports();
    }

    @FXML
    public void loadReports() {
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> new Object[]{
                        api.getDashboardSummary(),
                        api.getOverdueReport(0, 50).getContent(),
                        api.getActivityReport(0, 50).getContent()
                },
                res -> {
                    MainLayoutController.getInstance().setLoading(false);
                    DashboardSummaryModel s = (DashboardSummaryModel) res[0];
                    @SuppressWarnings("unchecked")
                    var overdue = (java.util.List<LoanModel>) res[1];
                    @SuppressWarnings("unchecked")
                    var activity = (java.util.List<LoanModel>) res[2];

                    summaryBannerLabel.setText(String.format(
                            "Books: %d  |  Copies: %d (%d available)  |  Members: %d  |  Active Loans: %d  |  Overdue: %d  |  Unpaid Fines: $%s",
                            s.getTotalBooks(), s.getTotalCopies(), s.getAvailableCopies(),
                            s.getTotalMembers(), s.getActiveLoans(), s.getOverdueLoans(), s.getUnpaidFinesTotal()));

                    overdueTable.setItems(FXCollections.observableArrayList(overdue));
                    activityTable.setItems(FXCollections.observableArrayList(activity));
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }
}
