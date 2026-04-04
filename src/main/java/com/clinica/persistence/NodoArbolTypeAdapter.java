package com.clinica.persistence;

import com.clinica.model.NodoArbol;
import com.clinica.model.Paciente;
import com.clinica.model.Doctor;
import com.clinica.model.Cita;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;

public class NodoArbolTypeAdapter implements JsonSerializer<NodoArbol<Object>>, JsonDeserializer<NodoArbol<Object>> {
    @Override
    public JsonElement serialize(NodoArbol<Object> src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject obj = new JsonObject();
        Object dato = src.getDato();
        obj.add("dato", context.serialize(dato));
        obj.addProperty("tipo", dato == null ? null : dato.getClass().getSimpleName());

        JsonArray hijos = new JsonArray();
        for (NodoArbol<Object> hijo : src.getHijos()) {
            hijos.add(serialize(hijo, typeOfSrc, context));
        }
        obj.add("hijos", hijos);
        return obj;
    }

    @Override
    public NodoArbol<Object> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        return deserialize(json, typeOfT, context, null);
    }

    private NodoArbol<Object> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context, String parentType) {
        JsonObject obj = json.getAsJsonObject();
        String tipo = obj.has("tipo") && !obj.get("tipo").isJsonNull() ? obj.get("tipo").getAsString() : null;
        JsonElement datoElement = obj.get("dato");
        Object dato = null;

        if (tipo != null) {
            switch (tipo) {
                case "Paciente":
                    dato = context.deserialize(datoElement, Paciente.class);
                    break;
                case "Doctor":
                    dato = context.deserialize(datoElement, Doctor.class);
                    break;
                case "Cita":
                    dato = context.deserialize(datoElement, Cita.class);
                    break;
                case "String":
                    dato = datoElement.getAsString();
                    break;
                case "Integer":
                    dato = datoElement.getAsInt();
                    break;
                case "Double":
                    dato = datoElement.getAsDouble();
                    break;
                case "Boolean":
                    dato = datoElement.getAsBoolean();
                    break;
                default:
                    dato = context.deserialize(datoElement, Object.class);
            }
        } else {
            // Backward compatibility: older JSON may not contain type metadata.
            if (datoElement != null && datoElement.isJsonPrimitive()) {
                dato = datoElement.getAsString();
            } else if (datoElement != null && datoElement.isJsonObject()) {
                JsonObject datoObj = datoElement.getAsJsonObject();
                if (datoObj.has("date") && datoObj.has("paciente") && datoObj.has("doctor")) {
                    dato = context.deserialize(datoElement, Cita.class);
                } else if (datoObj.has("id") && datoObj.has("nombre")) {
                    if ("Pacientes".equals(parentType)) {
                        dato = context.deserialize(datoElement, Paciente.class);
                    } else if ("Doctores".equals(parentType)) {
                        dato = context.deserialize(datoElement, Doctor.class);
                    } else {
                        dato = context.deserialize(datoElement, Paciente.class);
                    }
                } else {
                    dato = context.deserialize(datoElement, Object.class);
                }
            }
        }

        NodoArbol<Object> nodo = new NodoArbol<>(dato);
        JsonArray hijos = obj.getAsJsonArray("hijos");
        for (JsonElement hijoElem : hijos) {
            nodo.agregarHijo(deserialize(hijoElem, typeOfT, context, tipo != null ? tipo : nodeTypeFromDato(dato)));
        }
        return nodo;
    }

    private String nodeTypeFromDato(Object dato) {
        if (dato instanceof String) {
            return (String) dato;
        }
        if (dato instanceof Paciente) {
            return "Paciente";
        }
        if (dato instanceof Doctor) {
            return "Doctor";
        }
        if (dato instanceof Cita) {
            return "Cita";
        }
        return null;
    }
}
