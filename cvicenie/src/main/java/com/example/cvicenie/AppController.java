package com.example.cvicenie;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AppController {
    @FXML TableView<Student> table;
    @FXML TableColumn<Student, String> col_name;
    @FXML TableColumn<Student, String> col_surname;
    @FXML TableColumn<Student, Kurz> col_course;
    @FXML TableColumn<Student, String> col_date;
    @FXML TextField nameField, surnameField;
    @FXML ComboBox<Kurz> courseCombo;
    @FXML DatePicker date;

    private final ObservableList<Student> studentData = FXCollections.observableArrayList();
    private final ObservableList<Kurz> kurzData = FXCollections.observableArrayList();

    private final String URL = "jdbc:mysql://localhost/studenti";
    private final String USERNAME = "root";
    private final String PASSWORD = "";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d. M. yyyy");

    @FXML private void initialize() {
        table.setItems(studentData);
        courseCombo.setItems(kurzData);

        col_name.setCellValueFactory(c->c.getValue().nameProperty());
        col_surname.setCellValueFactory(c->c.getValue().surnameProperty());
        col_course.setCellValueFactory(c->c.getValue().courseProperty());
        col_date.setCellValueFactory(c->c.getValue().dateProperty());

        table.setOnMousePressed(e-> {
            Student s = table.getSelectionModel().getSelectedItem();
            if(s != null) {
                nameField.setText(s.getName());
                surnameField.setText(s.getSurname());
                courseCombo.setValue(s.getCourse());
                if(s.getDate() != null && !s.getDate().isBlank()) {
                    date.setValue(LocalDate.parse(s.getDate().trim(), DATE_FORMATTER));
                } else {
                    date.setValue(null);
                }
            }
        });
        refreshData();
    }

    @FXML private void addButt() {}

    @FXML private void updateButt() {
        Student selected = table.getSelectionModel().getSelectedItem();
        Kurz kurz = courseCombo.getValue();
        LocalDate selectedDate = date.getValue();
        if(selected == null || kurz == null || selectedDate == null) {
            showAlert(Alert.AlertType.ERROR, "Upozornenie", "Vyplnte vsetky udaje!");
            return;
        }
        try(Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            if(selected == null) {
                String sql = "INSERT INTO enrolment (name, surname, course, date, course_id) VALUES (?,?,?,?,?)";
                try(PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, nameField.getText());
                    ps.setString(2, surnameField.getText());
                    ps.setString(3, );
                }
            }
        }
    }

    @FXML private void deleteButt() {}

    private void refreshData() {
        try(Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            kurzData.clear();
            try(Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("SELECT id, name FROM course ORDER BY name")) {
                while(rs.next()) {
                    kurzData.add(new Kurz(rs.getInt("id"), rs.getString("name")));
                }
            }
            studentData.clear();
            String sql = "SELECT id,name,surname,date, course_id FROM enrollment ORDER BY id";
            try (Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
                while(rs.next()) {
                    Kurz kurz = findKurzById(rs.getInt("course_id"));
                    studentData.add(new Student(rs.getInt("id"), rs.getString("name"), rs.getString("surname"),kurz , rs.getString("date")));
                }
            }
            clearFields();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Chyba db", e.getMessage());
        }
    }

    private Kurz findKurzById(int id) {
        for(Kurz k : kurzData) {
            if(k.getId() == id) {
                return k;
            }
        }
        return null;
    }

    public void clearFields() {
        nameField.clear();
        surnameField.clear();
        date.setValue(null);
        courseCombo.setValue(null);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
