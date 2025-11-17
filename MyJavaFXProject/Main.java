import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.*;

public class Main extends Application {

    private TableView<Guest> table;
    private ObservableList<Guest> data;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Guest Registration");

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        TextField daysField = new TextField();
        daysField.setPromptText("Days");

        Button saveBtn = new Button("Save Guest");
        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            int days;

            try {
                days = Integer.parseInt(daysField.getText().trim());
            } catch (NumberFormatException ex) {
                showAlert("Days should be a number");
                return;
            }

            if (name.isEmpty()) {
                showAlert("Name is required");
                return;
            }

            insertGuest(name, phone, address, days);
            nameField.clear();
            phoneField.clear();
            addressField.clear();
            daysField.clear();

            loadGuests();
        });

        GridPane inputGrid = new GridPane();
        inputGrid.setPadding(new Insets(10));
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);
        inputGrid.add(new Label("Name:"), 0, 0);
        inputGrid.add(nameField, 1, 0);
        inputGrid.add(new Label("Phone:"), 0, 1);
        inputGrid.add(phoneField, 1, 1);
        inputGrid.add(new Label("Address:"), 0, 2);
        inputGrid.add(addressField, 1, 2);
        inputGrid.add(new Label("Days:"), 0, 3);
        inputGrid.add(daysField, 1, 3);
        inputGrid.add(saveBtn, 1, 4);

        table = new TableView<>();
        TableColumn<Guest, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Guest, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Guest, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Guest, String> addrCol = new TableColumn<>("Address");
        addrCol.setCellValueFactory(new PropertyValueFactory<>("address"));

        TableColumn<Guest, Integer> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(new PropertyValueFactory<>("days"));

        table.getColumns().addAll(idCol, nameCol, phoneCol, addrCol, daysCol);

        data = FXCollections.observableArrayList();
        table.setItems(data);

        VBox root = new VBox(10, inputGrid, table);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.show();

        loadGuests();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void insertGuest(String name, String phone, String address, int days) {
        String sql = "INSERT INTO guests (name, phone, address, days) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, address);
            pst.setInt(4, days);

            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("DB Error: " + e.getMessage());
        }
    }

    private void loadGuests() {
        data.clear();

        String sql = "SELECT id, name, phone, address, days FROM guests ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Guest g = new Guest(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getInt("days")
                );
                data.add(g);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("DB Error: " + e.getMessage());
        }
    }
}