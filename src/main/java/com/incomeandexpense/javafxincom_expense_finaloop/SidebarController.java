package com.incomeandexpense.javafxincom_expense_finaloop;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class SidebarController {

    @FXML private Button btnDashboard;
    @FXML private Button btnAddRecord;
    @FXML private Button btnRecords;
    @FXML private Button btnStatistics;
    @FXML private Button btnTheme;

    private Button currentActive = null;

    private static final String SIDEBAR_LIGHT =
        "-fx-background-color: #6C63FF;" +
        "-fx-effect: dropshadow(three-pass-box, rgba(108,99,255,0.35), 16, 0, 4, 0);";
    private static final String SIDEBAR_DARK =
        "-fx-background-color: #1A1035;" +
        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 16, 0, 4, 0);";

    private static final String LIGHT_IDLE =
        "-fx-background-color: transparent; -fx-alignment: BASELINE_LEFT;" +
        "-fx-cursor: hand; -fx-background-radius: 10; -fx-text-fill: rgba(255,255,255,0.75);";
    private static final String LIGHT_ACTIVE =
        "-fx-background-color: rgba(255,255,255,0.22); -fx-alignment: BASELINE_LEFT;" +
        "-fx-cursor: hand; -fx-background-radius: 10; -fx-text-fill: white;";
    private static final String DARK_IDLE =
        "-fx-background-color: transparent; -fx-alignment: BASELINE_LEFT;" +
        "-fx-cursor: hand; -fx-background-radius: 10; -fx-text-fill: rgba(200,180,255,0.6);";
    private static final String DARK_ACTIVE =
        "-fx-background-color: rgba(255,255,255,0.10); -fx-alignment: BASELINE_LEFT;" +
        "-fx-cursor: hand; -fx-background-radius: 10; -fx-text-fill: #A78BFA;";

    @FXML
    public void initialize() {
        setActiveButton(btnDashboard);
    }

    @FXML
    private void onDashboardClick() throws IOException {
        setActiveButton(btnDashboard);
        App.loadView("dashboard-view");
        afterLoad();
    }

    @FXML
    private void onAddRecordClick() throws IOException {
        setActiveButton(btnAddRecord);
        App.loadView("add-record");
        afterLoad();
    }

    @FXML
    private void onRecordsClick() throws IOException {
        setActiveButton(btnRecords);
        App.loadView("records-list-view");
        afterLoad();
    }

    @FXML
    private void onStatisticsClick() throws IOException {
        setActiveButton(btnStatistics);
        App.loadView("statistics-view");
        afterLoad();
    }

    @FXML
    private void onToggleThemeClick() {
        App.isDarkMode = !App.isDarkMode;

        VBox sidebar = (VBox) btnTheme.getParent();
        BorderPane root = (BorderPane) btnTheme.getScene().getRoot();

        if (App.isDarkMode) {
            btnTheme.setText("☀️  Light Mode");
            sidebar.setStyle(SIDEBAR_DARK);
            root.setStyle("-fx-background-color: #0F0A24;");
        } else {
            btnTheme.setText("🌙  Dark Mode");
            sidebar.setStyle(SIDEBAR_LIGHT);
            root.setStyle("-fx-background-color: #F0EFFF;");
        }

        applyContentBackground();
        applyLabelColors();  // ✅ recolor text after toggle
        setActiveButton(currentActive != null ? currentActive : btnDashboard);
    }

    /** Called after every navigation + theme toggle */
    private void afterLoad() {
        applyContentBackground();
        // Wait one frame so the new view's nodes exist in the scene graph
        Platform.runLater(this::applyLabelColors);
    }

    private void applyContentBackground() {
        BorderPane root = (BorderPane) btnTheme.getScene().getRoot();
        if (root.getCenter() != null) {
            root.getCenter().setStyle(App.isDarkMode
                ? "-fx-background-color: #0F0A24;"
                : "-fx-background-color: #F0EFFF;");
        }
    }

    /**
     * Walks every Label in the current center view and applies
     * light or dark text colors based on font size (title vs subtitle vs body).
     *
     * Title   (size >= 20) → bright white-ish:  #E2D9F3  /  #1A102F
     * Subtitle(size >= 13) → muted purple:       #9785C7  /  #7C6FAD
     * Body    (size < 13)  → soft purple:        #C4B5FD  /  #4C3E8F
     */
    private void applyLabelColors() {
        BorderPane root = (BorderPane) btnTheme.getScene().getRoot();
        if (root.getCenter() == null) return;

        for (Node node : root.getCenter().lookupAll(".label")) {
            if (node instanceof Label) {
                Label lbl = (Label) node;
                double size = lbl.getFont().getSize();

                if (App.isDarkMode) {
                    if (size >= 20) {
                        lbl.setStyle(lbl.getStyle() + "; -fx-text-fill: #E2D9F3;");
                    } else if (size >= 13) {
                        lbl.setStyle(lbl.getStyle() + "; -fx-text-fill: #9785C7;");
                    } else {
                        lbl.setStyle(lbl.getStyle() + "; -fx-text-fill: #C4B5FD;");
                    }
                } else {
                    // Restore original light mode colors by font size
                    if (size >= 20) {
                        lbl.setStyle(lbl.getStyle() + "; -fx-text-fill: #1A102F;");
                    } else if (size >= 13) {
                        lbl.setStyle(lbl.getStyle() + "; -fx-text-fill: #7C6FAD;");
                    } else {
                        lbl.setStyle(lbl.getStyle() + "; -fx-text-fill: #4C3E8F;");
                    }
                }
            }
        }
    }

    private void setActiveButton(Button activeBtn) {
        if (btnDashboard == null) return;
        currentActive = activeBtn;
        String idle   = App.isDarkMode ? DARK_IDLE   : LIGHT_IDLE;
        String active = App.isDarkMode ? DARK_ACTIVE : LIGHT_ACTIVE;
        btnDashboard.setStyle(idle);
        btnAddRecord.setStyle(idle);
        btnRecords.setStyle(idle);
        btnStatistics.setStyle(idle);
        if (activeBtn != null) activeBtn.setStyle(active);
    }
}