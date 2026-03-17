module com.incomeandexpense.javafxincom_expense_finaloop {
    requires javafx.controls;
    requires javafx.fxml;
	requires javafx.base;

    opens com.incomeandexpense.javafxincom_expense_finaloop to javafx.fxml;
    exports com.incomeandexpense.javafxincom_expense_finaloop;
}
