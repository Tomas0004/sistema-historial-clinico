package com.clinica.model;

import java.time.LocalDate;

public class Cita {
    private LocalDate date;
    private Paciente paciente;
    private Doctor doctor;
    
    public Cita(LocalDate date, Paciente paciente, Doctor doctor) {
        this.date = date;
        this.paciente = paciente;
        this.doctor = doctor;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    @Override
    public String toString() {
        return "Cita [date=" + date + ", paciente=" + paciente + ", doctor=" + doctor + "]";
    }
}
