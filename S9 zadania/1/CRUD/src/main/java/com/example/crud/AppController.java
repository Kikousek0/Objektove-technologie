package com.example.crud;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;

public class AppController {
    @FXML private TableView<produkt> table;
    @FXML private TableColumn<produkt, String> col_name;
    @FXML private TableColumn<produkt, Number> col_quantity;
    @FXML private TableColumn<produkt, Double> col_price;
    @FXML private TableColumn<produkt, String> col_category;
    @FXML private ComboBox<Category> combo;
    @FXML private Label status;
    @FXML private TextField text1, text2, text3;
    @FXML private Spinner<Integer> spinner;

    private ObservableList<Category> categoryData = FXCollections.observableArrayList();
    private ObservableList<produkt> produktData = FXCollections.observableArrayList();

    private final String URL = "jdbc:mysql://localhost/product";
    private final String USERNAME = "root";
    private final String PASSWORD = "";

    @FXML private void initialize() {
        table.setItems(produktData);
        combo.setItems(categoryData);
        spinner.setValueFactory((new SpinnerValueFactory.IntegerSpinnerValueFactory(0,1000000,0)));
        col_name.setCellValueFactory(c-> c.getValue().getNameProperty());
        col_category.setCellValueFactory(c-> new ReadOnlyStringWrapper(c.getValue().getCategory().getName()));
        col_price.setCellValueFactory(c-> c.getValue().getPriceProperty());
        col_quantity.setCellValueFactory(c-> c.getValue().getQuantityProperty());

        table.setOnMousePressed(e->{
            produkt p = table.getSelectionModel().getSelectedItem();
            if(p != null) {
                text2.setText(p.getName());
                text3.setText(p.getPrice().toString());
            }
        });
    }

    @FXML public void refresh() {
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            categoryData.clear();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name FROM category ORDER BY name")) {
                while (rs.next()) {
                    categoryData.add(new Category(rs.getInt("id"), rs.getString("name")));
                }
            }
            produktData.clear();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name, price, quantity, category_id FROM product ORDER BY id")) {
                while (rs.next()) {
                    Category category = null;
                    int categoryId = rs.getInt("category_id");
                    for (Category c : categoryData) {
                        if (c.getId() == categoryId) {
                            category = c;
                            break;
                        }
                    }
                    if (category != null) {
                        produktData.add(new produkt(rs.getInt("id"), rs.getString("name"),
                                rs.getDouble("price"), rs.getInt("quantity"), category));
                    }
                }
            }
            clearFields();
            status.setText("Produkty načítané");
        } catch (SQLException e) {
            status.setText("Chyba DB: " + e.getMessage());
        }
    }

    public void clearFields() {
        text1.clear();
        text2.clear();
        text3.clear();
    }

    @FXML public void addButt() {
        String sql = "INSERT INTO product (name, price, quantity, category_id, created_at, updated_at) VALUES (?,?,?,?,NOW(),NOW())";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, text2.getText());
            ps.setDouble(2, Double.parseDouble(text3.getText()));
            ps.setInt(3, spinner.getValue());
            ps.setInt(4, combo.getValue().getId());
            ps.executeUpdate();
            refresh();
            status.setText("Produkt pridaný");
        } catch (SQLException e) {
            status.setText("Chyba DB: " + e.getMessage());
        }
    }

    @FXML public void delButt() {

    }
}
