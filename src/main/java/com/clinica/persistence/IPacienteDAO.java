package com.clinica.persistence;
import com.clinica.model.NodoArbol;

public interface IPacienteDAO {
    void guardar(NodoArbol<Object> raiz, String ruta);
    NodoArbol<Object> cargar(String ruta);
}