package com.clinica.model;

import java.util.ArrayList;
import java.util.List;

public class NodoArbol<T> {
    private T dato;
    private List<NodoArbol<T>> hijos;

    public NodoArbol(T dato) {
        this.dato = dato;
        this.hijos = new ArrayList<>();
    }

    // Inserción O(1)
    public void agregarHijo(NodoArbol<T> hijo) {
        this.hijos.add(hijo);
    }

    public T getDato() { return dato; }
    public List<NodoArbol<T>> getHijos() { return hijos; }

    @Override
    public String toString() {
        return "NodoArbol [dato=" + dato + ", hijos=" + hijos + "]";
    }
}