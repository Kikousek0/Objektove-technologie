package com.example.cvicenie;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

public class Student {
    private SimpleIntegerProperty id = new SimpleIntegerProperty();
    private SimpleStringProperty name = new SimpleStringProperty();
    private SimpleStringProperty surname = new SimpleStringProperty();
    private SimpleObjectProperty<Kurz> course = new SimpleObjectProperty<>();
    private SimpleStringProperty date = new SimpleStringProperty();

    public Student(int id, String name, String surname, Kurz course, String date) {
        this.id.set(id);
        this.name.set(name);
        this.surname.set(surname);
        this.course.set(course);
        this.date.set(date);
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

    public String getName() {
        return name.get();
    }

    public SimpleStringProperty nameProperty() {
        return name;
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getSurname() {
        return surname.get();
    }

    public SimpleStringProperty surnameProperty() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname.set(surname);
    }

    public Kurz getCourse() {
        return course.get();
    }

    public SimpleObjectProperty<Kurz> courseProperty() {
        return course;
    }

    public void setCourse(Kurz course) {
        this.course.set(course);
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
}
