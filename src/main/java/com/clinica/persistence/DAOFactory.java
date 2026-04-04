package com.clinica.persistence;

public class DAOFactory {
    public static IPacienteDAO getDAO(String tipo) {
        if (tipo.equalsIgnoreCase("JSON")) return JsonPacienteDAO.getInstancia();
       
        if (tipo.equalsIgnoreCase("XML")) throw new RuntimeException("¡Falta implementar XML!");
        return null;
    }
}