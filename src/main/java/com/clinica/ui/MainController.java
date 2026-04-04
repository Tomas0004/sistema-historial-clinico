package com.clinica.ui;

import com.clinica.logic.HistoriaClinicaManager;
import com.clinica.model.Paciente;
import com.clinica.model.Doctor;
import com.clinica.model.Cita;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.beans.property.SimpleStringProperty;
import java.time.LocalDate;

public class MainController {
    @FXML private VBox sectionData;
    @FXML private VBox sectionSchedule;
    @FXML private VBox sectionReport;

    @FXML private TextField txtNombre, txtID, txtDoctorId, txtDoctorNombre;
    @FXML private TextArea txtAreaReporte;
    @FXML private ComboBox<Paciente> comboPaciente;
    @FXML private ComboBox<Doctor> comboDoctor;
    @FXML private DatePicker datePicker;
    @FXML private TableView<Paciente> tablePacientes;
    @FXML private TableColumn<Paciente, String> colPacId;
    @FXML private TableColumn<Paciente, String> colPacNombre;
    @FXML private TableView<Doctor> tableDoctores;
    @FXML private TableColumn<Doctor, String> colDocId;
    @FXML private TableColumn<Doctor, String> colDocNombre;
    @FXML private TableView<Cita> tableCitas;
    @FXML private TableColumn<Cita, String> colFecha;
    @FXML private TableColumn<Cita, String> colPaciente;
    @FXML private TableColumn<Cita, String> colDoctor;

    private HistoriaClinicaManager manager = new HistoriaClinicaManager();

    @FXML
    public void initialize() {
        colPacId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        colPacNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colDocId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        colDocNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colFecha.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate().toString()));
        colPaciente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPaciente().getNombre()));
        colDoctor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDoctor().getNombre()));

        showSection(sectionData);
        updateTables();
    }

    private void showSection(VBox visibleSection) {
        sectionData.setVisible(false);
        sectionData.setManaged(false);
        sectionSchedule.setVisible(false);
        sectionSchedule.setManaged(false);
        sectionReport.setVisible(false);
        sectionReport.setManaged(false);

        visibleSection.setVisible(true);
        visibleSection.setManaged(true);
    }

    private void updateTables() {
        tablePacientes.setItems(FXCollections.observableArrayList(manager.getPacientes()));
        tableDoctores.setItems(FXCollections.observableArrayList(manager.getDoctores()));
        tableCitas.setItems(FXCollections.observableArrayList(manager.getCitas()));
        comboPaciente.setItems(FXCollections.observableArrayList(manager.getPacientes()));
        comboDoctor.setItems(FXCollections.observableArrayList(manager.getDoctores()));
    }

    private void saveData() {
        manager.guardar();
        updateTables();
    }

    private void appendReport(String message) {
        txtAreaReporte.appendText(message + "\n");
    }

    @FXML
    public void onShowDataSection() {
        showSection(sectionData);
    }

    @FXML
    public void onShowScheduleSection() {
        showSection(sectionSchedule);
        updateTables();
    }

    @FXML
    public void onShowReportSection() {
        showSection(sectionReport);
        txtAreaReporte.setText(manager.generarReporte());
    }

    @FXML
    public void onAddPaciente() {
        String id = txtID.getText().trim();
        String nombre = txtNombre.getText().trim();
        if (!id.isEmpty() && !nombre.isEmpty()) {
            manager.agregarPaciente(new Paciente(id, nombre));
            saveData();
            appendReport("Paciente añadido.");
            txtID.clear();
            txtNombre.clear();
        }
    }

    @FXML
    public void onAddDoctor() {
        String id = txtDoctorId.getText().trim();
        String nombre = txtDoctorNombre.getText().trim();
        if (!id.isEmpty() && !nombre.isEmpty()) {
            manager.agregarDoctor(new Doctor(id, nombre));
            saveData();
            appendReport("Doctor añadido.");
            txtDoctorId.clear();
            txtDoctorNombre.clear();
        }
    }

    @FXML
    public void onSchedule() {
        Paciente paciente = comboPaciente.getValue();
        Doctor doctor = comboDoctor.getValue();
        LocalDate fecha = datePicker.getValue();
        if (paciente != null && doctor != null && fecha != null) {
            manager.agregarCita(paciente, new Cita(fecha, paciente, doctor));
            saveData();
            appendReport("Cita agendada.");
            datePicker.setValue(null);
        }
    }

    @FXML
    public void onCancel() {
        Cita seleccionada = tableCitas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            manager.cancelarCita(seleccionada);
            saveData();
            appendReport("Cita cancelada.");
        }
    }

    @FXML
    public void onGenerateJSON() {
        saveData();
        appendReport("JSON generado.");
    }

    @FXML
    public void onGenerarReporte() {
        txtAreaReporte.setText(manager.generarReporte());
    }
}
