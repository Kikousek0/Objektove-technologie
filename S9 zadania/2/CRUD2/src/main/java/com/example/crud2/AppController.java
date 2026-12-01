package com.example.crud2;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;
import java.time.LocalDate;

public class AppController {
    @FXML private TableView<Vydaj> table;
    @FXML private TableColumn<Vydaj, Number> col_id;
    @FXML private TableColumn<Vydaj, Number> col_price;
    @FXML private TableColumn<Vydaj, String> col_date;
    @FXML private TableColumn<Vydaj, Shop> col_shop;
    @FXML private TableColumn<Vydaj, Category> col_category;
    @FXML private TextField searchField;
    @FXML private TextField priceField;
    @FXML private DatePicker date;
    @FXML private ComboBox<Category> categoryCombo;
    @FXML private ComboBox<Shop> shopCombo;

    private final ObservableList<Vydaj> vydajData = FXCollections.observableArrayList();
    private final ObservableList<Category> categoryData = FXCollections.observableArrayList();
    private final ObservableList<Shop> shopData = FXCollections.observableArrayList();
    private final FilteredList<Vydaj> filteredData = new FilteredList<>(vydajData, p-> true);

    private final String URL = "jdbc:mysql://localhost/obchod";
    private final String USERNAME = "root";
    private final String PASSWORD = "";

    @FXML private void initialize() {
        table.setItems(filteredData);
        categoryCombo.setItems(categoryData);
        shopCombo.setItems(shopData);

        col_id.setCellValueFactory(c->c.getValue().idProperty());
        col_price.setCellValueFactory(c->c.getValue().priceProperty());
        col_date.setCellValueFactory(c->c.getValue().dateProperty());
        col_shop.setCellValueFactory(c->c.getValue().shopProperty());
        col_category.setCellValueFactory(c->c.getValue().categoryProperty());

        table.setOnMousePressed(e->{
            Vydaj v = table.getSelectionModel().getSelectedItem();
            if(v != null) {
                priceField.setText(Double.toString(v.getPrice()));
                if(v.getDate() != null && !v.getDate().isBlank()) {
                    date.setValue(LocalDate.parse(v.getDate()));
                } else {
                    date.setValue(null);
                }
                shopCombo.setValue(v.getShop());
                categoryCombo.setValue(v.getCategory());
            }
        });

        searchField.textProperty().addListener(((observable, oldValue, newValue) -> {
            String query = newValue == null ? "" : newValue.trim().toLowerCase();
            filteredData.setPredicate(v->{
                if(query.isEmpty()) {
                    return true;
                }
                Category cat = v.getCategory();
                return cat != null && cat.getName() != null && cat.getName().toLowerCase().contains(query);
            });
        }));
        refreshData();
    }

    public void refreshData() {
        try(Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            categoryData.clear();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name FROM category ORDER BY name")) {
                while (rs.next()) {
                    categoryData.add(new Category(rs.getInt("id"), rs.getString("name")));
                }
            }
            vydajData.clear();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id,name FROM shop ORDER BY name")) {
                while (rs.next()) {
                    shopData.add(new Shop(rs.getInt("id"), rs.getString("name")));
                }
            }
            vydajData.clear();
            String sql = "SELECT id, price, date, shop_id, category_id FROM expense ORDER BY id";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    Category category = findCategoryById(rs.getInt("category_id"));
                    Shop shop = findShopById(rs.getInt("shop_id"));

                    if(category != null && shop != null) {
                        vydajData.add(new Vydaj(rs.getInt("id"),rs.getDouble("price"),rs.getString("date"), shop, category));
                    }
                }
            }
            clearFields();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Chyba DB", e.getMessage());
        }
    }

    private Category findCategoryById(int id) {
        for(Category c : categoryData) {
            if(c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    private Shop findShopById(int id) {
        for(Shop s : shopData) {
            if(s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public void clearFields() {
        table.getSelectionModel().clearSelection();
        priceField.clear();
        date.setValue(null);
        shopCombo.setValue(null);
        categoryCombo.setValue(null);
    }

    @FXML public void addButt() {
        clearFields();
    }

    @FXML public void delButt() {
        Vydaj selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Upozornenie", "Najprv vyberte záznam");
            return;
        }

        String shopName = selected.getShop() != null ? selected.getShop().getName() : "";
        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Naozaj chcete zmazať výdaj (" + selected.getPrice() + "," + shopName + ")?",
                ButtonType.YES,
                ButtonType.NO
        );
        alert.setHeaderText("Potvrdenie vymazania");

        if (alert.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        String sql = "DELETE FROM expense WHERE id=?";
        try(Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selected.getId());
            ps.executeUpdate();

            refreshData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Chyba pri mazaní", e.getMessage());
        }
    }

    @FXML public void saveButt() {
        Vydaj selected = table.getSelectionModel().getSelectedItem();

        Shop selectedShop = shopCombo.getValue();
        Category selectedCategory = categoryCombo.getValue();
        LocalDate selectedDate = date.getValue();

        if(selectedDate == null || selectedShop == null || selectedCategory == null) {
            showAlert(Alert.AlertType.WARNING, "Chýbajúce údaje", "Doplňte všetky údaje");
            return;
        }

        double parsedPrice;
        try {
            parsedPrice = Double.parseDouble(priceField.getText().trim().replace(',','.'));
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Neplatná suma.", e.getMessage());
            return;
        }

        try(Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            if (selected == null) {
                String sql = "INSERT INTO expense (price, date, shop_id, category_id) VALUES (?,?,?,?)";
                try(PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setDouble(1, parsedPrice);
                    ps.setDate(2, Date.valueOf(selectedDate));
                    ps.setInt(3, selectedShop.getId());
                    ps.setInt(4, selectedCategory.getId());
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE expense SET price=?, date=?, shop_id=?, category_id=? WHERE id=?";
                try(PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setDouble(1, parsedPrice);
                    ps.setDate(2, Date.valueOf(selectedDate));
                    ps.setInt(3, selectedShop.getId());
                    ps.setInt(4, selectedCategory.getId());
                    ps.setInt(5, selected.getId());
                    ps.executeUpdate();
                }
            }
            refreshData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Chyba pri ukladaní", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
