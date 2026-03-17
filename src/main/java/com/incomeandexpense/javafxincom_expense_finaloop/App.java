package com.incomeandexpense.javafxincom_expense_finaloop;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    public static final ObservableList<Record> recordList = FXCollections.observableArrayList();
    public static BorderPane mainLayout;

    // ✅ Global dark mode flag — read by StatisticsController when drawing charts
    public static boolean isDarkMode = false;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("main-layout.fxml"));
        Parent root = loader.load();
        mainLayout = (BorderPane) root;

        scene = new Scene(root, 1100, 700);
        stage.setTitle("Income & Expense Manager");
        stage.setScene(scene);

        loadData();
        recordList.addListener((javafx.collections.ListChangeListener<Record>) change -> saveData());

        stage.show();
        loadView("dashboard-view");
    }

    public static void loadView(String fxml) throws IOException {
        if (mainLayout != null) {
            mainLayout.setCenter(loadFXML(fxml));
        }
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

    private static final String FILE_NAME = "my_records.dat";

    public static void saveData() {
        try (java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(
                new java.io.FileOutputStream(FILE_NAME))) {
            java.util.List<Record> listToSave = new java.util.ArrayList<>(recordList);
            oos.writeObject(listToSave);
        } catch (java.io.IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static void loadData() {
        java.io.File file = new java.io.File(FILE_NAME);
        if (!file.exists()) return;
        try (java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.FileInputStream(FILE_NAME))) {
            java.util.List<Record> loadedList = (java.util.List<Record>) ois.readObject();
            recordList.clear();
            recordList.addAll(loadedList);
            System.out.println("Loaded: โหลดข้อมูลจากเครื่องสำเร็จ!");
        } catch (java.io.IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}