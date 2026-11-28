package com.library.fx.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.library.fx.model.*;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LibraryApiService {
    private static final LibraryApiService INSTANCE = new LibraryApiService();
    private final ApiClient api = new ApiClient();

    private LibraryApiService() {}

    public static LibraryApiService getInstance() {
        return INSTANCE;
    }

    public UserSession login(String email, String password) {
        Map<String, Object> body = Map.of("email", email, "password", password);
        UserSession session = api.post("/auth/login", body, UserSession.class);
        SessionManager.getInstance().setCurrentSession(session);
        return session;
    }

    public UserSession register(String fullName, String email, String password, String phone, String address) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("password", password);
        body.put("phone", phone);
        body.put("address", address);
        return register(body);
    }

    public UserSession register(Map<String, Object> payload) {
        UserSession session = api.post("/auth/register", payload, UserSession.class);
        SessionManager.getInstance().setCurrentSession(session);
        return session;
    }

    public MemberModel getCurrentProfile() {
        return api.get("/auth/me", MemberModel.class);
    }

    public DashboardSummaryModel getDashboardSummary() {
        return api.get("/reports/dashboard", DashboardSummaryModel.class);
    }

    public List<CategoryModel> getCategories() {
        return api.get("/categories", new TypeReference<>() {});
    }

    public CategoryModel createCategory(String name, String description) {
        return api.post("/categories", Map.of("name", name, "description", description == null ? "" : description), CategoryModel.class);
    }

    public PageResponse<BookModel> searchBooks(String search, Long categoryId, boolean availableOnly, int page, int size) {
        StringBuilder q = new StringBuilder("/books?page=" + page + "&size=" + size);
        if (search != null && !search.isBlank()) q.append("&search=").append(encode(search));
        if (categoryId != null) q.append("&categoryId=").append(categoryId);
        if (availableOnly) q.append("&availableOnly=true");
        return api.get(q.toString(), new TypeReference<>() {});
    }

    public BookModel getBook(Long id) {
        return api.get("/books/" + id, BookModel.class);
    }

    public BookModel createBook(Map<String, Object> payload) {
        return api.post("/books", payload, BookModel.class);
    }

    public BookModel updateBook(Long id, Map<String, Object> payload) {
        return api.put("/books/" + id, payload, BookModel.class);
    }

    public void deleteBook(Long id) {
        api.delete("/books/" + id);
    }

    public BookCopyModel addBookCopy(Long bookId, String barcode, String conditionNotes) {
        return api.post("/books/" + bookId + "/copies",
                Map.of("barcode", barcode, "status", "AVAILABLE", "conditionNotes", conditionNotes == null ? "" : conditionNotes),
                BookCopyModel.class);
    }

    public PageResponse<MemberModel> searchUsers(String role, String search, int page, int size) {
        StringBuilder q = new StringBuilder("/members?page=" + page + "&size=" + size);
        if (role != null && !role.isBlank()) q.append("&role=").append(encode(role));
        if (search != null && !search.isBlank()) q.append("&search=").append(encode(search));
        return api.get(q.toString(), new TypeReference<>() {});
    }

    public MemberModel createUser(Map<String, Object> payload) {
        return api.post("/members", payload, MemberModel.class);
    }

    public MemberModel updateUser(Long id, Map<String, Object> payload) {
        return api.put("/members/" + id, payload, MemberModel.class);
    }

    public MemberModel updateOwnProfile(String fullName, String phone, String address) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("phone", phone);
        body.put("address", address);
        return api.put("/members/profile", body, MemberModel.class);
    }

    public PageResponse<LoanModel> searchLoans(String status, String search, int page, int size) {
        StringBuilder q = new StringBuilder("/loans?page=" + page + "&size=" + size);
        if (status != null && !status.isBlank()) q.append("&status=").append(encode(status));
        if (search != null && !search.isBlank()) q.append("&search=").append(encode(search));
        return api.get(q.toString(), new TypeReference<>() {});
    }

    public LoanModel issueLoan(Long memberId, Long bookId, Long bookCopyId, String notes) {
        Map<String, Object> body = new HashMap<>();
        body.put("memberId", memberId);
        if (bookCopyId != null) body.put("bookCopyId", bookCopyId);
        if (bookId != null) body.put("bookId", bookId);
        if (notes != null) body.put("notes", notes);
        return api.post("/loans/issue", body, LoanModel.class);
    }

    public LoanModel returnLoan(Long loanId, String notes) {
        Map<String, Object> body = notes != null ? Map.of("notes", notes) : Map.of();
        return api.post("/loans/" + loanId + "/return", body, LoanModel.class);
    }

    public LoanModel returnLoanByBarcode(String barcode, String notes) {
        Map<String, Object> body = notes != null ? Map.of("notes", notes) : Map.of();
        return api.post("/loans/return-by-barcode?barcode=" + encode(barcode), body, LoanModel.class);
    }

    public LoanModel renewLoan(Long loanId) {
        return api.post("/loans/" + loanId + "/renew", null, LoanModel.class);
    }

    public PageResponse<ReservationModel> searchReservations(String status, String search, int page, int size) {
        StringBuilder q = new StringBuilder("/reservations?page=" + page + "&size=" + size);
        if (status != null && !status.isBlank()) q.append("&status=").append(encode(status));
        if (search != null && !search.isBlank()) q.append("&search=").append(encode(search));
        return api.get(q.toString(), new TypeReference<>() {});
    }

    public ReservationModel createReservation(Long bookId, Long memberId) {
        Map<String, Object> body = new HashMap<>();
        body.put("bookId", bookId);
        if (memberId != null) body.put("memberId", memberId);
        return api.post("/reservations", body, ReservationModel.class);
    }

    public ReservationModel cancelReservation(Long id) {
        return api.post("/reservations/" + id + "/cancel", null, ReservationModel.class);
    }

    public ReservationModel fulfillReservation(Long id) {
        return api.post("/reservations/" + id + "/fulfill", null, ReservationModel.class);
    }

    public PageResponse<FineModel> searchFines(String status, String search, int page, int size) {
        StringBuilder q = new StringBuilder("/fines?page=" + page + "&size=" + size);
        if (status != null && !status.isBlank()) q.append("&status=").append(encode(status));
        if (search != null && !search.isBlank()) q.append("&search=").append(encode(search));
        return api.get(q.toString(), new TypeReference<>() {});
    }

    public FineModel createFine(Long memberId, Long loanId, BigDecimal amount, String reason) {
        Map<String, Object> body = new HashMap<>();
        body.put("memberId", memberId);
        if (loanId != null) body.put("loanId", loanId);
        body.put("amount", amount);
        body.put("reason", reason);
        return api.post("/fines", body, FineModel.class);
    }

    public FineModel payFine(Long id) {
        return api.post("/fines/" + id + "/pay", null, FineModel.class);
    }

    public FineModel waiveFine(Long id) {
        return api.post("/fines/" + id + "/waive", null, FineModel.class);
    }

    public PageResponse<LoanModel> getOverdueReport(int page, int size) {
        return api.get("/reports/overdue?page=" + page + "&size=" + size, new TypeReference<>() {});
    }

    public PageResponse<LoanModel> getActivityReport(int page, int size) {
        return api.get("/reports/activity?page=" + page + "&size=" + size, new TypeReference<>() {});
    }

    public LibrarySettingsModel getSettings() {
        return api.get("/settings", LibrarySettingsModel.class);
    }

    public LibrarySettingsModel updateSettings(LibrarySettingsModel settings) {
        return api.put("/settings", settings, LibrarySettingsModel.class);
    }

    public PageResponse<FeedbackModel> searchFeedbacks(String status, String category, String search, int page, int size) {
        StringBuilder q = new StringBuilder("/feedbacks?page=" + page + "&size=" + size);
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) q.append("&status=").append(encode(status));
        if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) q.append("&category=").append(encode(category));
        if (search != null && !search.isBlank()) q.append("&search=").append(encode(search));
        return api.get(q.toString(), new TypeReference<>() {});
    }

    public FeedbackModel submitFeedback(String category, String title, String comments, int rating) {
        Map<String, Object> body = new HashMap<>();
        body.put("category", category);
        body.put("title", title);
        body.put("comments", comments);
        body.put("rating", rating);
        return api.post("/feedbacks", body, FeedbackModel.class);
    }

    public FeedbackModel respondFeedback(Long id, String response, String status) {
        Map<String, Object> body = new HashMap<>();
        body.put("response", response);
        if (status != null && !status.isBlank()) body.put("status", status);
        return api.post("/feedbacks/" + id + "/respond", body, FeedbackModel.class);
    }

    public FeedbackModel updateFeedbackStatus(Long id, String status) {
        return api.patch("/feedbacks/" + id + "/status?status=" + encode(status), null, FeedbackModel.class);
    }

    private String encode(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
