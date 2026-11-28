package com.library.fx.controller;

import com.library.fx.model.BookModel;
import com.library.fx.model.CategoryModel;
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
import java.util.List;
import java.util.Map;

public class CatalogueController {

    @FXML private TextField searchField;
    @FXML private ComboBox<CategoryModel> categoryFilter;
    @FXML private CheckBox availableOnlyCheck;
    @FXML private Button addBookBtn;
    @FXML private Button editBookBtn;
    @FXML private Button deleteBookBtn;
    @FXML private Label pageInfoLabel;

    @FXML private TableView<BookModel> booksTable;
    @FXML private TableColumn<BookModel, String> colIsbn;
    @FXML private TableColumn<BookModel, String> colTitle;
    @FXML private TableColumn<BookModel, String> colAuthor;
    @FXML private TableColumn<BookModel, String> colCategory;
    @FXML private TableColumn<BookModel, String> colShelf;
    @FXML private TableColumn<BookModel, String> colAvailability;

    private final LibraryApiService api = LibraryApiService.getInstance();
    private int currentPage = 0;
    private int totalPages = 1;
    private List<CategoryModel> categories = List.of();

    @FXML
    public void initialize() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();
        boolean isAdmin = session != null && session.isAdmin();
        addBookBtn.setVisible(isStaff);
        addBookBtn.setManaged(isStaff);
        editBookBtn.setVisible(isStaff);
        editBookBtn.setManaged(isStaff);
        deleteBookBtn.setVisible(isAdmin);
        deleteBookBtn.setManaged(isAdmin);

        colIsbn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIsbn()));
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        colAuthor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuthor()));
        colCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoryName()));
        colShelf.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getShelfLocation()));
        colAvailability.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAvailableCopies() + " / " + c.getValue().getTotalCopies() + " available"));

        booksTable.setPlaceholder(new Label("No books found matching your criteria."));
        loadCategories();
        loadBooks();
    }

    private void loadCategories() {
        AsyncTaskUtil.run(
                api::getCategories,
                list -> {
                    this.categories = list;
                    CategoryModel all = new CategoryModel();
                    all.setId(null);
                    all.setName("All Categories");
                    var items = FXCollections.<CategoryModel>observableArrayList();
                    items.add(all);
                    items.addAll(list);
                    categoryFilter.setItems(items);
                    categoryFilter.getSelectionModel().selectFirst();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    public void handleSearch() {
        currentPage = 0;
        loadBooks();
    }

    @FXML
    public void prevPage() {
        if (currentPage > 0) {
            currentPage--;
            loadBooks();
        }
    }

    @FXML
    public void nextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage++;
            loadBooks();
        }
    }

    private void loadBooks() {
        String search = searchField.getText();
        CategoryModel selectedCat = categoryFilter.getValue();
        Long catId = selectedCat != null ? selectedCat.getId() : null;
        boolean avail = availableOnlyCheck.isSelected();

        MainLayoutController.getInstance().setLoading(true);
        AsyncTaskUtil.run(
                () -> api.searchBooks(search, catId, avail, currentPage, 12),
                page -> {
                    MainLayoutController.getInstance().setLoading(false);
                    booksTable.setItems(FXCollections.observableArrayList(page.getContent()));
                    totalPages = Math.max(1, page.getTotalPages());
                    pageInfoLabel.setText("Page " + (page.getNumber() + 1) + " of " + totalPages + " (" + page.getTotalElements() + " books)");
                },
                err -> {
                    MainLayoutController.getInstance().setLoading(false);
                    MainLayoutController.getInstance().showError(err.getMessage());
                }
        );
    }

    @FXML
    private void handleViewDetails() {
        BookModel selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showInfo("Select a Book", "Please select a book from the table first.");
            return;
        }
        MainLayoutController.getInstance().openBookDetails(selected.getId());
    }

    @FXML
    private void handleQuickBorrow() {
        BookModel selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showInfo("Select a Book", "Please select a book from the table to issue or borrow.");
            return;
        }
        if (selected.getAvailableCopies() <= 0) {
            AlertUtil.showInfo("Unavailable", "No copies of \"" + selected.getTitle() + "\" are currently available. You can place a hold request from View Details.");
            return;
        }

        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isStaff = session != null && session.isStaff();

        if (isStaff) {
            // Staff can choose which member to issue to
            MainLayoutController.getInstance().setLoading(true);
            AsyncTaskUtil.run(
                    () -> api.searchUsers("MEMBER", null, 0, 100).getContent(),
                    members -> {
                        MainLayoutController.getInstance().setLoading(false);
                        if (members.isEmpty()) {
                            AlertUtil.showInfo("No Members", "No registered members found. Please register a member first.");
                            return;
                        }
                        ChoiceDialog<com.library.fx.model.MemberModel> dialog = new ChoiceDialog<>(members.get(0), members);
                        dialog.setTitle("Issue Book to Member");
                        dialog.setHeaderText("Issue \"" + selected.getTitle() + "\"");
                        dialog.setContentText("Select Member:");
                        dialog.showAndWait().ifPresent(chosen -> {
                            MainLayoutController.getInstance().setLoading(true);
                            AsyncTaskUtil.run(
                                    () -> api.issueLoan(chosen.getId(), selected.getId(), null, "Issued from Catalogue"),
                                    loan -> {
                                        MainLayoutController.getInstance().setLoading(false);
                                        MainLayoutController.getInstance().showSuccess(
                                                "✓ Issued \"" + loan.getBookTitle() + "\" to " + loan.getMemberName() + " (Due: " + loan.getDueDate() + ")");
                                        loadBooks();
                                    },
                                    err -> {
                                        MainLayoutController.getInstance().setLoading(false);
                                        MainLayoutController.getInstance().showError(err.getMessage());
                                    }
                            );
                        });
                    },
                    err -> {
                        MainLayoutController.getInstance().setLoading(false);
                        MainLayoutController.getInstance().showError(err.getMessage());
                    }
            );
        } else {
            // Member direct borrow / self-checkout
            if (!AlertUtil.confirm("Confirm Borrow", "Borrow \"" + selected.getTitle() + "\" for 14 days?")) {
                return;
            }
            MainLayoutController.getInstance().setLoading(true);
            AsyncTaskUtil.run(
                    () -> api.issueLoan(session.getUserId(), selected.getId(), null, "Member self-checkout"),
                    loan -> {
                        MainLayoutController.getInstance().setLoading(false);
                        MainLayoutController.getInstance().showSuccess(
                                "✓ Book borrowed successfully! Due date: " + loan.getDueDate());
                        loadBooks();
                    },
                    err -> {
                        MainLayoutController.getInstance().setLoading(false);
                        MainLayoutController.getInstance().showError(err.getMessage());
                    }
            );
        }
    }

    @FXML
    private void handleAddBook() {
        showBookDialog(null);
    }

    @FXML
    private void handleEditBook() {
        BookModel selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showInfo("Select a Book", "Please select a book to edit.");
            return;
        }
        showBookDialog(selected);
    }

    @FXML
    private void handleDeleteBook() {
        BookModel selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showInfo("Select a Book", "Please select a book to delete.");
            return;
        }
        if (!AlertUtil.confirm("Delete Book", "Delete \"" + selected.getTitle() + "\"? This cannot be undone.")) {
            return;
        }
        AsyncTaskUtil.run(
                () -> {
                    api.deleteBook(selected.getId());
                    return null;
                },
                v -> {
                    MainLayoutController.getInstance().showSuccess("Book deleted.");
                    loadBooks();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    private void showBookDialog(BookModel existing) {
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add New Book" : "Edit Book");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField isbn = new TextField(existing != null ? existing.getIsbn() : "");
        TextField title = new TextField(existing != null ? existing.getTitle() : "");
        TextField author = new TextField(existing != null ? existing.getAuthor() : "");
        TextField publisher = new TextField(existing != null && existing.getPublisher() != null ? existing.getPublisher() : "");
        TextField year = new TextField(existing != null && existing.getPublicationYear() != null ? String.valueOf(existing.getPublicationYear()) : "2024");
        ComboBox<CategoryModel> catCombo = new ComboBox<>(FXCollections.observableArrayList(categories));
        if (existing != null) {
            categories.stream().filter(c -> c.getId().equals(existing.getCategoryId())).findFirst().ifPresent(catCombo::setValue);
        } else if (!categories.isEmpty()) {
            catCombo.getSelectionModel().selectFirst();
        }
        TextField shelf = new TextField(existing != null && existing.getShelfLocation() != null ? existing.getShelfLocation() : "");
        TextField copies = new TextField("1");
        TextArea desc = new TextArea(existing != null && existing.getDescription() != null ? existing.getDescription() : "");
        desc.setPrefRowCount(3);

        grid.addRow(0, new Label("ISBN*:"), isbn);
        grid.addRow(1, new Label("Title*:"), title);
        grid.addRow(2, new Label("Author*:"), author);
        grid.addRow(3, new Label("Publisher:"), publisher);
        grid.addRow(4, new Label("Year:"), year);
        grid.addRow(5, new Label("Category*:"), catCombo);
        grid.addRow(6, new Label("Shelf Location:"), shelf);
        if (existing == null) grid.addRow(7, new Label("Initial Copies:"), copies);
        grid.addRow(8, new Label("Description:"), desc);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            Map<String, Object> map = new HashMap<>();
            map.put("isbn", isbn.getText().trim());
            map.put("title", title.getText().trim());
            map.put("author", author.getText().trim());
            map.put("publisher", publisher.getText().trim());
            try { map.put("publicationYear", Integer.parseInt(year.getText().trim())); } catch (Exception ignored) {}
            if (catCombo.getValue() != null) map.put("categoryId", catCombo.getValue().getId());
            map.put("shelfLocation", shelf.getText().trim());
            map.put("description", desc.getText().trim());
            if (existing == null) {
                try { map.put("initialCopies", Integer.parseInt(copies.getText().trim())); } catch (Exception e) { map.put("initialCopies", 1); }
            }
            return map;
        });

        dialog.showAndWait().ifPresent(payload -> AsyncTaskUtil.run(
                () -> existing == null ? api.createBook(payload) : api.updateBook(existing.getId(), payload),
                saved -> {
                    MainLayoutController.getInstance().showSuccess("Saved book: " + saved.getTitle());
                    loadBooks();
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        ));
    }
}
