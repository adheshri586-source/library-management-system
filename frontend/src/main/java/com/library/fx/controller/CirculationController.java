package com.library.fx.controller;

import com.library.fx.model.BookModel;
import com.library.fx.model.LoanModel;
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
import javafx.scene.layout.VBox;

public class CirculationController {

    @FXML private Label issueHeaderLabel;
    @FXML private ComboBox<MemberModel> memberCombo;
    @FXML private ComboBox<BookModel> bookCombo;
    @FXML private TextField notesField;
    @FXML private Button issueBtn;

    @FXML private VBox barcodeReturnCard;
    @FXML private TextField barcodeReturnField;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button returnBtn;
    @FXML private Label pageInfoLabel;

    @FXML private TableView<LoanModel> loansTable;
    @FXML private TableColumn<LoanModel, String> colBook;
    @FXML private TableColumn<LoanModel, String> colBarcode;
    @FXML private TableColumn<LoanModel, String> colMember;
    @FXML private TableColumn<LoanModel, String> colIssueDate;
    @FXML private TableColumn<LoanModel, String> colDueDate;
    @FXML private TableColumn<LoanModel, String> colReturnDate;
    @FXML private TableColumn<LoanModel, String> colRenewals;
    @FXML private TableColumn<LoanModel, String> colStatus;

    private final LibraryApiService api = LibraryApiService.getInstance();
    private int currentPage = 0;
    private int totalPages = 1;

    @FXML
    public void initialize() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();

        if (!isStaff) {
            issueHeaderLabel.setText("Borrow a Book (Self-Checkout)");
            memberCombo.setVisible(false);
            memberCombo.setManaged(false);
            issueBtn.setText("✓ Borrow Book");
            colMember.setVisible(false);
        } else {
            issueHeaderLabel.setText("Issue Book to Member");
            issueBtn.setText("✓ Issue Book");
        }

        statusFilter.setItems(FXCollections.observableArrayList("ALL", "ACTIVE", "OVERDUE", "RETURNED"));
        statusFilter.setValue("ALL");

        colBook.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
        colBarcode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBarcode()));
        colMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        colIssueDate.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIssueDate())));
        colDueDate.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDueDate())));
        colReturnDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getReturnDate() != null ? c.getValue().getReturnDate().toString() : "-"));
        colRenewals.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getRenewalCount())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isOverdue() ? "OVERDUE (" + c.getValue().getOverdueDays() + "d)" : c.getValue().getStatus()));

        bookCombo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(BookModel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle() + " (" + item.getAvailableCopies() + " available)");
            }
        });
        bookCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(BookModel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle() + " (" + item.getAvailableCopies() + " available)");
            }
        });

        loansTable.setPlaceholder(new Label("No loans found."));
        loadDropdowns();
        loadLoans();
    }

    private void loadDropdowns() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();

        AsyncTaskUtil.run(
                () -> {
                    var books = api.searchBooks(null, null, true, 0, 100).getContent();
                    java.util.List<MemberModel> members = isStaff
                            ? api.searchUsers("MEMBER", null, 0, 100).getContent()
                            : java.util.List.of();
                    return new Object[]{books, members};
                },
                res -> {
                    @SuppressWarnings("unchecked")
                    var books = (java.util.List<BookModel>) res[0];
                    @SuppressWarnings("unchecked")
                    var members = (java.util.List<MemberModel>) res[1];

                    bookCombo.setItems(FXCollections.observableArrayList(books));
                    if (isStaff) {
                        memberCombo.setItems(FXCollections.observableArrayList(members));
                    }
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    public void handleSearch() {
        currentPage = 0;
        loadLoans();
    }

    @FXML public void prevPage() { if (currentPage > 0) { currentPage--; loadLoans(); } }
    @FXML public void nextPage() { if (currentPage + 1 < totalPages) { currentPage++; loadLoans(); } }

    private void loadLoans() {
        String status = "ALL".equals(statusFilter.getValue()) ? null : statusFilter.getValue();
        String search = searchField.getText();
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.searchLoans(status, search, currentPage, 12),
                page -> {
                    MainLayoutController.getInstance().setLoading(false);
                    loansTable.setItems(FXCollections.observableArrayList(page.getContent()));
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
    private void handleIssueBook() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();

        Long targetMemberId;
        if (isStaff) {
            MemberModel selectedMember = memberCombo.getValue();
            if (selectedMember == null) {
                AlertUtil.showInfo("Member Required", "Please select a member to issue the book to.");
                return;
            }
            targetMemberId = selectedMember.getId();
        } else {
            targetMemberId = session != null ? session.getUserId() : null;
        }

        BookModel selectedBook = bookCombo.getValue();
        if (selectedBook == null) {
            AlertUtil.showInfo("Book Required", "Please select a book to issue.");
            return;
        }

        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.issueLoan(targetMemberId, selectedBook.getId(), null, notesField.getText()),
                loan -> {
                    MainLayoutController.getInstance().setLoading(false);
                    notesField.clear();
                    MainLayoutController.getInstance().showSuccess(
                            "✓ Successfully issued \"" + loan.getBookTitle() + "\" (Due Date: " + loan.getDueDate() + ")");
                    loadDropdowns();
                    loadLoans();
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleReturnLoan() {
        LoanModel selected = loansTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showInfo("Select Loan", "Please select a loan from the table to return.");
            return;
        }
        if ("RETURNED".equalsIgnoreCase(selected.getStatus())) {
            AlertUtil.showInfo("Already Returned", "This book loan has already been marked as returned.");
            return;
        }
        if (!AlertUtil.confirm("Confirm Return", "Process return for \"" + selected.getBookTitle() + "\"?")) {
            return;
        }

        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.returnLoan(selected.getId(), "Returned via desk"),
                loan -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showSuccess("✓ Successfully returned \"" + loan.getBookTitle() + "\".");
                    loadDropdowns();
                    loadLoans();
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleReturnByBarcode() {
        String barcode = barcodeReturnField.getText() != null ? barcodeReturnField.getText().trim() : "";
        if (barcode.isEmpty()) {
            AlertUtil.showInfo("Barcode Required", "Please enter or scan the barcode of the book copy to return.");
            return;
        }

        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.returnLoanByBarcode(barcode, "Returned by barcode scan"),
                loan -> {
                    MainLayoutController.getInstance().setLoading(false);
                    barcodeReturnField.clear();
                    MainLayoutController.getInstance().showSuccess(
                            "✓ Returned \"" + loan.getBookTitle() + "\" (Barcode: " + loan.getBarcode() + ")");
                    loadDropdowns();
                    loadLoans();
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleRenewLoan() {
        LoanModel selected = loansTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showInfo("Select Loan", "Please select an active loan to renew.");
            return;
        }
        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.renewLoan(selected.getId()),
                loan -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showSuccess("✓ Loan renewed! New due date: " + loan.getDueDate());
                    loadLoans();
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }
}
