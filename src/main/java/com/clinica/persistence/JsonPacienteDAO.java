package com.clinica.persistence;

import com.clinica.model.Cita;
import com.clinica.model.Doctor;
import com.clinica.model.NodoArbol;
import com.clinica.model.Paciente;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileWriter;
import java.io.FileReader;
import java.time.LocalDate;

public class JsonPacienteDAO implements IPacienteDAO {
    private static JsonPacienteDAO instancia;
    private Gson gson;

    private JsonPacienteDAO() {
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .setPrettyPrinting()
                .create();
    }

    public static JsonPacienteDAO getInstancia() {
        if (instancia == null) instancia = new JsonPacienteDAO();
        return instancia;
    }

    @Override
    public void guardar(NodoArbol<Object> raiz, String ruta) {
        try (FileWriter writer = new FileWriter(ruta)) {
            gson.toJson(toJson(raiz), writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JsonObject toJson(NodoArbol<Object> nodo) {
        JsonObject obj = new JsonObject();
        Object dato = nodo.getDato();
        obj.addProperty("tipo", dato == null ? "String" : dato.getClass().getSimpleName());
        obj.add("dato", datoToJson(dato));

        JsonArray hijos = new JsonArray();
        for (NodoArbol<Object> hijo : nodo.getHijos()) {
            hijos.add(toJson(hijo));
        }
        obj.add("hijos", hijos);
        return obj;
    }

    private JsonElement datoToJson(Object dato) {
        if (dato == null) {
            return JsonNull.INSTANCE;
        }
        return gson.toJsonTree(dato);
    }

    @Override
    public NodoArbol<Object> cargar(String ruta) {
        try (FileReader reader = new FileReader(ruta)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject()) {
                return null;
            }
            return fromJson(element.getAsJsonObject());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private NodoArbol<Object> fromJson(JsonObject obj) {
        String tipo = obj.has("tipo") && !obj.get("tipo").isJsonNull() ? obj.get("tipo").getAsString() : "String";
        JsonElement datoElement = obj.get("dato");
        Object dato = parseDato(tipo, datoElement);

        NodoArbol<Object> nodo = new NodoArbol<>(dato);
        JsonArray hijos = obj.getAsJsonArray("hijos");
        for (JsonElement hijo : hijos) {
            nodo.agregarHijo(fromJson(hijo.getAsJsonObject()));
        }
        return nodo;
    }

    private Object parseDato(String tipo, JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        switch (tipo) {
            case "Paciente":
                return gson.fromJson(element, Paciente.class);
            case "Doctor":
                return gson.fromJson(element, Doctor.class);
            case "Cita":
                return gson.fromJson(element, Cita.class);
            default:
                return element.getAsString();
        }
    }
}
