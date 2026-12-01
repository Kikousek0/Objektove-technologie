package com.example.crud2;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

public class Vydaj {
    private SimpleIntegerProperty id = new SimpleIntegerProperty();
    private SimpleDoubleProperty price = new SimpleDoubleProperty();
    private SimpleStringProperty date = new SimpleStringProperty();
    private SimpleObjectProperty<Shop> shop = new SimpleObjectProperty<>();
    private SimpleObjectProperty<Category> category = new SimpleObjectProperty<>();

    public Vydaj(int id, Double price, String date, Shop shop, Category category) {
        this.id.set(id);
        this.price.set(price);
        this.date.set(date);
        this.shop.set(shop);
        this.category.set(category);
    }

    public int getId() {
        return id.get();
    }

    public SimpleIntegerProperty idProperty() {
        return id;
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public double getPrice() {
        return price.get();
    }

    public SimpleDoubleProperty priceProperty() {
        return price;
    }

    public void setPrice(double price) {
        this.price.set(price);
    }

    public String getDate() {
        return date.get();
    }

    public SimpleStringProperty dateProperty() {
        return date;
    }

    public void setDate(String date) {
        this.date.set(date);
    }

    public Shop getShop() {
        return shop.get();
    }

    public SimpleObjectProperty<Shop> shopProperty() {
        return shop;
    }

    public void setShop(Shop shop) {
        this.shop.set(shop);
    }

    public Category getCategory() {
        return category.get();
    }

    public SimpleObjectProperty<Category> categoryProperty() {
        return category;
    }

    public void setCategory(Category category) {
        this.category.set(category);
    }
}
