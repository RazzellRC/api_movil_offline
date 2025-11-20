package com.example.api_movil_offline;

/**
 * Clase modelo que representa un Rol en la base de datos
 */
public class Rol {
    private int idRol;
    private String nombreRol;
    
    public Rol() {
    }
    
    public Rol(int idRol, String nombreRol) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
    }
    
    public int getIdRol() {
        return idRol;
    }
    
    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }
    
    public String getNombreRol() {
        return nombreRol;
    }
    
    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }
}


