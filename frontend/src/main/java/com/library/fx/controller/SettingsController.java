package com.library.fx.controller;

import com.library.fx.model.LibrarySettingsModel;
import com.library.fx.model.UserSession;
import com.library.fx.service.LibraryApiService;
import com.library.fx.service.SessionManager;
import com.library.fx.util.AsyncTaskUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

public class SettingsController {

    @FXML private TextField profileNameField;
    @FXML private TextField profileEmailField;
    @FXML private TextField profilePhoneField;
    @FXML private TextField profileAddressField;

    @FXML private VBox adminSettingsCard;
    @FXML private TextField loanDurationField;
    @FXML private TextField maxLoansField;
    @FXML private TextField maxRenewalsField;
    @FXML private TextField dailyFineField;
    @FXML private TextField holdDaysField;

    @FXML private VBox categoryCard;
    @FXML private TextField newCategoryNameField;
    @FXML private TextField newCategoryDescField;

    private final LibraryApiService api = LibraryApiService.getInstance();

    @FXML
    public void initialize() {
        UserSession session = SessionManager.getInstance().getCurrentSession();
        boolean isAdmin = session != null && session.isAdmin();
        boolean isStaff = session != null && session.isStaff();
        adminSettingsCard.setVisible(isAdmin);
        adminSettingsCard.setManaged(isAdmin);
        categoryCard.setVisible(isStaff);
        categoryCard.setManaged(isStaff);

        loadProfile();
        if (isAdmin) loadSettings();
    }

    private void loadProfile() {
        AsyncTaskUtil.run(
                api::getCurrentProfile,
                me -> {
                    profileNameField.setText(me.getFullName());
                    profileEmailField.setText(me.getEmail());
                    profilePhoneField.setText(me.getPhone() != null ? me.getPhone() : "");
                    profileAddressField.setText(me.getAddress() != null ? me.getAddress() : "");
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    private void loadSettings() {
        AsyncTaskUtil.run(
                api::getSettings,
                s -> {
                    loanDurationField.setText(String.valueOf(s.getLoanDurationDays()));
                    maxLoansField.setText(String.valueOf(s.getMaxLoansPerMember()));
                    maxRenewalsField.setText(String.valueOf(s.getMaxRenewals()));
                    dailyFineField.setText(s.getDailyFineRate().toString());
                    holdDaysField.setText(String.valueOf(s.getReservationHoldDays()));
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    private void handleSaveProfile() {
        AsyncTaskUtil.run(
                () -> api.updateOwnProfile(
                        profileNameField.getText().trim(),
                        profilePhoneField.getText().trim(),
                        profileAddressField.getText().trim()),
                updated -> MainLayoutController.getInstance().showSuccess("Profile updated!"),
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }

    @FXML
    private void handleSaveSettings() {
        try {
            LibrarySettingsModel model = new LibrarySettingsModel();
            model.setLoanDurationDays(Integer.parseInt(loanDurationField.getText().trim()));
            model.setMaxLoansPerMember(Integer.parseInt(maxLoansField.getText().trim()));
            model.setMaxRenewals(Integer.parseInt(maxRenewalsField.getText().trim()));
            model.setDailyFineRate(new BigDecimal(dailyFineField.getText().trim()));
            model.setReservationHoldDays(Integer.parseInt(holdDaysField.getText().trim()));

            AsyncTaskUtil.run(
                    () -> api.updateSettings(model),
                    saved -> MainLayoutController.getInstance().showSuccess("Library settings saved."),
                    err -> MainLayoutController.getInstance().showError(err.getMessage())
            );
        } catch (NumberFormatException e) {
            MainLayoutController.getInstance().showError("Please enter valid numeric values for all settings.");
        }
    }

    @FXML
    private void handleCreateCategory() {
        String name = newCategoryNameField.getText() != null ? newCategoryNameField.getText().trim() : "";
        if (name.isEmpty()) {
            MainLayoutController.getInstance().showError("Category name is required.");
            return;
        }
        AsyncTaskUtil.run(
                () -> api.createCategory(name, newCategoryDescField.getText()),
                cat -> {
                    newCategoryNameField.clear();
                    newCategoryDescField.clear();
                    MainLayoutController.getInstance().showSuccess("Added category: " + cat.getName());
                },
                err -> MainLayoutController.getInstance().showError(err.getMessage())
        );
    }
}
