package com.clinica.logic;

import com.clinica.model.NodoArbol;
import com.clinica.model.Paciente;
import com.clinica.model.Doctor;
import com.clinica.model.Cita;
import com.clinica.persistence.DAOFactory;
import java.util.List;
import java.util.ArrayList;

public class HistoriaClinicaManager {
    private static final String FILE_PATH = "datos.json";
    private static final String PACIENTES = "Pacientes";
    private static final String DOCTORES = "Doctores";

    private NodoArbol<Object> raiz;

    public HistoriaClinicaManager() {
        cargar();
        if (raiz == null) {
            raiz = new NodoArbol<>("Hospital UPTC Sogamoso");
            raiz.agregarHijo(new NodoArbol<>(PACIENTES));
            raiz.agregarHijo(new NodoArbol<>(DOCTORES));
        }
    }

    public void guardar() {
        DAOFactory.getDAO("JSON").guardar(raiz, FILE_PATH);
    }

    public void agregarPaciente(Paciente paciente) {
        NodoArbol<Object> pacientesNode = findNode(raiz, PACIENTES);
        if (pacientesNode != null) {
            pacientesNode.agregarHijo(new NodoArbol<>(paciente));
        }
    }

    public void agregarDoctor(Doctor doctor) {
        NodoArbol<Object> doctoresNode = findNode(raiz, DOCTORES);
        if (doctoresNode != null) {
            doctoresNode.agregarHijo(new NodoArbol<>(doctor));
        }
    }

    public void agregarCita(Paciente paciente, Cita cita) {
        NodoArbol<Object> pacienteNode = findNodeById(PACIENTES, paciente.getId());
        if (pacienteNode != null) {
            pacienteNode.agregarHijo(new NodoArbol<>(cita));
        }
    }

    public void cancelarCita(Cita cita) {
        NodoArbol<Object> pacientesNode = findNode(raiz, PACIENTES);
        if (pacientesNode != null) {
            for (NodoArbol<Object> pacienteNode : pacientesNode.getHijos()) {
                pacienteNode.getHijos().removeIf(hijo -> hijo.getDato() instanceof Cita && hijo.getDato().equals(cita));
            }
        }
    }

    public List<Paciente> getPacientes() {
        List<Paciente> lista = new ArrayList<>();
        NodoArbol<Object> pacientesNode = findNode(raiz, PACIENTES);
        if (pacientesNode != null) {
            for (NodoArbol<Object> hijo : pacientesNode.getHijos()) {
                if (hijo.getDato() instanceof Paciente) {
                    lista.add((Paciente) hijo.getDato());
                }
            }
        }
        return lista;
    }

    public List<Doctor> getDoctores() {
        List<Doctor> lista = new ArrayList<>();
        NodoArbol<Object> doctoresNode = findNode(raiz, DOCTORES);
        if (doctoresNode != null) {
            for (NodoArbol<Object> hijo : doctoresNode.getHijos()) {
                if (hijo.getDato() instanceof Doctor) {
                    lista.add((Doctor) hijo.getDato());
                }
            }
        }
        return lista;
    }

    public List<Cita> getCitas() {
        List<Cita> lista = new ArrayList<>();
        NodoArbol<Object> pacientesNode = findNode(raiz, PACIENTES);
        if (pacientesNode != null) {
            for (NodoArbol<Object> pacienteNode : pacientesNode.getHijos()) {
                for (NodoArbol<Object> citaNode : pacienteNode.getHijos()) {
                    if (citaNode.getDato() instanceof Cita) {
                        lista.add((Cita) citaNode.getDato());
                    }
                }
            }
        }
        return lista;
    }

    private NodoArbol<Object> findNode(NodoArbol<Object> node, String dato) {
        if (node == null) return null;
        Object nodeDato = node.getDato();
        if (dato.equals(nodeDato)) return node;
        for (NodoArbol<Object> hijo : node.getHijos()) {
            NodoArbol<Object> encontrado = findNode(hijo, dato);
            if (encontrado != null) return encontrado;
        }
        return null;
    }

    private NodoArbol<Object> findNodeById(String raizDeBusqueda, String id) {
        NodoArbol<Object> nodoBase = findNode(raiz, raizDeBusqueda);
        if (nodoBase != null) {
            for (NodoArbol<Object> hijo : nodoBase.getHijos()) {
                if (hijo.getDato() instanceof Paciente && ((Paciente) hijo.getDato()).getId().equals(id)) {
                    return hijo;
                }
            }
        }
        return null;
    }

    public void cargar() {
        NodoArbol<Object> loaded = DAOFactory.getDAO("JSON").cargar(FILE_PATH);
        if (loaded != null) {
            this.raiz = loaded;
        }
    }

    public String generarReporte() {
        StringBuilder sb = new StringBuilder();
        recorrerDFS(raiz, "", sb);
        return sb.toString();
    }

    private void recorrerDFS(NodoArbol<Object> nodo, String prefijo, StringBuilder sb) {
        if (nodo == null) return;
        sb.append(prefijo).append(nodo.getDato()).append("\n");
        for (NodoArbol<Object> hijo : nodo.getHijos()) {
            recorrerDFS(hijo, prefijo + "  ", sb);
        }
    }

    public NodoArbol<Object> getRaiz() {
        return raiz;
    }
}
