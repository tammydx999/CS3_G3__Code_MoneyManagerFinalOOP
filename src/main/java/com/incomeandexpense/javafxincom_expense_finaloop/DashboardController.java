package com.incomeandexpense.javafxincom_expense_finaloop;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.text.DecimalFormat;

public class DashboardController {

    // เชื่อมต่อกับ Label ยอดเงิน 4 กล่องด้านบน
    @FXML private Label incomeLabel;
    @FXML private Label expenseLabel;
    @FXML private Label balanceLabel;
    @FXML private Label totalRecordsLabel;

    // เชื่อมต่อกับตารางด้านล่าง
    @FXML private TableView<Record> recentTable;
    @FXML private TableColumn<Record, String> nameColumn;
    @FXML private TableColumn<Record, Double> amountColumn;
    @FXML private TableColumn<Record, String> dateColumn;

    // ตัวจัดรูปแบบตัวเลขให้มีลูกน้ำ (,) และทศนิยม 2 ตำแหน่ง
    private final DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");

    @FXML
    public void initialize() {
        // 1. ตั้งค่าให้คอลัมน์ดึงข้อมูลจากออบเจ็กต์ Record มาแสดง
        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
        amountColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getAmount()));
        dateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDate().toString()));

        // 2. นำลิสต์ข้อมูลทั้งหมดไปใส่ในตาราง
        recentTable.setItems(App.recordList);

        // 3. คำนวณยอดเงินทันทีที่เปิดหน้านี้ขึ้นมา
        updateDashboard();

        // 4. ดักจับการเปลี่ยนแปลง (ถ้ามีการบันทึกข้อมูลใหม่ ให้คำนวณยอดใหม่ทันที)
        App.recordList.addListener((ListChangeListener<Record>) change -> {
            updateDashboard();
        });
    }

    // ฟังก์ชันสำหรับคำนวณยอดเงินทั้งหมด
    private void updateDashboard() {
        double totalIncome = 0;
        double totalExpense = 0;

        // วนลูปอ่านข้อมูลทุกรายการที่ถูกบันทึกไว้
        for (Record record : App.recordList) {
            if (record.getType() == Type.INCOME) {
                totalIncome += record.getAmount();
            } else if (record.getType() == Type.EXPENSE) {
                totalExpense += record.getAmount();
            }
        }

        // คำนวณยอดคงเหลือ
        double balance = totalIncome - totalExpense;

        // นำตัวเลขที่คำนวณได้ไปแสดงบนหน้าจอ (พร้อมจัดฟอร์แมตใส่ลูกน้ำ)
        incomeLabel.setText(currencyFormat.format(totalIncome));
        expenseLabel.setText(currencyFormat.format(totalExpense));
        balanceLabel.setText(currencyFormat.format(balance));
        
        // แสดงจำนวนรายการทั้งหมดที่มีในระบบ
        totalRecordsLabel.setText(String.valueOf(App.recordList.size()));
    }
}