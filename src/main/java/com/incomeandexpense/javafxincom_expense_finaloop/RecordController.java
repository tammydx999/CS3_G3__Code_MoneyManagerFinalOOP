package com.incomeandexpense.javafxincom_expense_finaloop;

import java.time.LocalDate;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ListCell;

public class RecordController {

    @FXML private TextField titleField;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private TextArea noteField;
    @FXML private ComboBox<Category> categoryCombobox;
    @FXML private ComboBox<Type> typeCombobox;

    private static final String COMBO_STYLE =
        "-fx-background-color: #F8F7FF;" +
        "-fx-background-radius: 10;" +
        "-fx-border-color: #C4B5FD;" +
        "-fx-border-radius: 10;" +
        "-fx-border-width: 1.5;" +
        "-fx-font-size: 13;";

    @FXML
    public void initialize() {
        datePicker.setValue(LocalDate.now());
        typeCombobox.getItems().setAll(Type.values());

        // ✅ Force dark text on the ComboBox button cell (the visible selected value)
        styleComboBox(typeCombobox);
        styleComboBox(categoryCombobox);

        typeCombobox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                ObservableList<Category> filteredCategories = FXCollections.observableArrayList();
                for (Category cat : Category.values()) {
                    if (cat.getType() == newValue) {
                        filteredCategories.add(cat);
                    }
                }
                categoryCombobox.setItems(filteredCategories);
                categoryCombobox.setValue(null);
            }
        });
    }

    /**
     * Sets a custom ButtonCell on the ComboBox so the selected text
     * always renders in dark color (#1A102F), regardless of theme inheritance.
     */
    private <T> void styleComboBox(ComboBox<T> combo) {
        combo.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(combo.getPromptText());
                    setStyle("-fx-text-fill: #B0A8D4;"); // prompt color
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: #1A102F; -fx-background-color: transparent; -fx-font-size: 13;");
                }
            }
        });
    }

    @FXML
    private void handdleSaveRecord() {
        String recordTitle = titleField.getText().trim();
        String recordAmountText = amountField.getText().trim();
        LocalDate date = datePicker.getValue();
        Category category = categoryCombobox.getValue();
        Type type = typeCombobox.getValue();
        String recordNote = noteField.getText().trim();

        if (recordTitle.isEmpty() || recordAmountText.isEmpty() || date == null || category == null || type == null) {
            showWarning("Please complete all the required fields!");
            return;
        }

        try {
            double recordAmount = Double.parseDouble(recordAmountText);
            Record record = new Record(recordTitle, category, recordAmount, date, type, recordNote);
            App.recordList.add(record);
            clearInform();
        } catch (NumberFormatException e) {
            showWarning("Amount must be a number!");
        }
    }

    @FXML
    public void handleDeletRecord(Record record) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText("Remove \"" + record.getTitle() + "\"?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            App.recordList.remove(record);
        }
    }

    public void clearInform() {
        titleField.clear();
        amountField.clear();
        noteField.clear();
        datePicker.setValue(LocalDate.now());
        categoryCombobox.setValue(null);
        typeCombobox.setValue(null);
        categoryCombobox.getItems().clear();
        // Re-apply button cell after clear so prompt text shows correctly
        styleComboBox(typeCombobox);
        styleComboBox(categoryCombobox);
    }

    public void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText("Validation Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}