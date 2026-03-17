package com.incomeandexpense.javafxincom_expense_finaloop;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.Callback;

import java.util.Optional;

public class RecordsController {

    // เชื่อมต่อตัวแปรกับหน้า UI (FXML)
    @FXML private TableView<Record> recordsTable;
    @FXML private TableColumn<Record, String> nameCol;
    @FXML private TableColumn<Record, String> categoryCol;
    @FXML private TableColumn<Record, Double> amountCol;
    @FXML private TableColumn<Record, String> dateCol;
    @FXML private TableColumn<Record, String> typeCol;
    @FXML private TableColumn<Record, Void> actionCol; 
    @FXML private Label recordCountLabel;

    // ⭐ 1. เพิ่มตัวแปรสำหรับ Search Bar และ Filter ComboBox ให้ตรงกับ fx:id ใน FXML
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterComboBox;

    @FXML
    public void initialize() {
        // ดึงข้อมูลจาก Object มาใส่ให้ตรงกับแต่ละคอลัมน์ในตาราง
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
        categoryCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCategory().toString()));
        amountCol.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getAmount()));
        dateCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDate().toString()));
        typeCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType().toString()));

        setupDeleteButton();

        // ⭐ 2. เพิ่มตัวเลือกให้ ComboBox
        filterComboBox.getItems().addAll("All Types", "Income", "Expense");
        filterComboBox.setValue("All Types"); // ค่าเริ่มต้น

        // ⭐ 3. นำ App.recordList มาหุ้มด้วย FilteredList เพื่อใช้สำหรับการกรอง
        FilteredList<Record> filteredData = new FilteredList<>(App.recordList, b -> true);

        // ⭐ 4. สร้างการตอบสนองเมื่อผู้ใช้พิมพ์ค้นหา (Search)
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updatePredicate(filteredData);
        });

        // ⭐ 5. สร้างการตอบสนองเมื่อผู้ใช้เปลี่ยนประเภท (Filter)
        filterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            updatePredicate(filteredData);
        });

        // ⭐ 6. หุ้มด้วย SortedList อีกชั้นเพื่อให้ตารางยังคงกดเรียงลำดับคอลัมน์ A-Z ได้
        SortedList<Record> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(recordsTable.comparatorProperty());

        // ⭐ 7. เซ็ตข้อมูลที่กรองและเรียงลำดับแล้วลงในตาราง (แทนของเดิม)
        recordsTable.setItems(sortedData);

        // อัปเดตตัวเลขแสดงจำนวนเรคคอร์ด
        updateRecordCount();
        
        // ดักจับการเปลี่ยนแปลง: ถ้ามีการเพิ่ม/ลบข้อมูลหลัก ให้มันอัปเดตตัวเลข
        App.recordList.addListener((ListChangeListener<Record>) change -> {
            updateRecordCount();
        });
        
        // ⭐ 8. ถ้าผลการค้นหา/กรองเปลี่ยน ให้จำนวน "Showing X records" อัปเดตตามด้วย
        sortedData.addListener((ListChangeListener<Record>) change -> {
            updateRecordCount();
        });
    }

    // ⭐ ฟังก์ชันสำหรับตรวจสอบเงื่อนไขการกรองข้อมูล
    private void updatePredicate(FilteredList<Record> filteredData) {
        filteredData.setPredicate(record -> {
            // ดึงค่าที่กำลังค้นหาอยู่
            String searchText = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
            String filterType = filterComboBox.getValue();

            // เงื่อนไขที่ 1: กรองตามประเภท (Income/Expense)
            boolean matchType = true;
            if (filterType != null && !filterType.equals("All Types")) {
                // ใช้ getDisplayName() เพื่อเอาเฉพาะข้อความไปเทียบโดยไม่มีไอคอนอีโมจิ
                matchType = record.getType().getDisplayName().equalsIgnoreCase(filterType);
            }

            // เงื่อนไขที่ 2: กรองตามชื่อ (Name)
            boolean matchSearch = true;
            if (!searchText.isEmpty()) {
                matchSearch = record.getTitle().toLowerCase().contains(searchText);
            }

            // ต้องผ่านทั้งสองเงื่อนไขตารางถึงจะนำมาแสดง
            return matchType && matchSearch;
        });
    }

    // ฟังก์ชันสำหรับวาดปุ่ม Delete ลงในแต่ละแถวของตาราง (เหมือนเดิมของคุณ)
    private void setupDeleteButton() {
        Callback<TableColumn<Record, Void>, TableCell<Record, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Record, Void> call(final TableColumn<Record, Void> param) {
                return new TableCell<>() {
                    private final Button btn = new Button("Delete");
                    {
                        btn.setStyle("-fx-background-color: #FC8181; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;");
                        btn.setOnAction(event -> {
                            Record data = getTableView().getItems().get(getIndex());
                            handleDelete(data);
                        });
                        
                        setAlignment(javafx.geometry.Pos.CENTER);
                    }
                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(btn);
                        }
                    }
                };
            }
        };
        actionCol.setCellFactory(cellFactory);
    }

    // ฟังก์ชันสำหรับการกดยืนยันการลบข้อมูล (เหมือนเดิมของคุณ)
    private void handleDelete(Record record) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete '" + record.getTitle() + "'?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            App.recordList.remove(record); 
            System.out.println("Delete success!!");
        }
    }

    // ฟังก์ชันสำหรับนับจำนวนข้อมูลทั้งหมด
    private void updateRecordCount() {
        // ⭐ เปลี่ยนมานับจากข้อมูลที่กำลังแสดงในตาราง (recordsTable.getItems()) แทน App.recordList
        int count = recordsTable.getItems().size();
        recordCountLabel.setText("Showing " + count + " records");
    }
}