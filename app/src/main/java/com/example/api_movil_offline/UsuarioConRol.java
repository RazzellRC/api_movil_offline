package com.example.api_movil_offline;

/**
 * Clase modelo que representa la vista combinada de Usuario con su Rol
 * Esta clase se usa para mostrar los datos en el RecyclerView
 * Contiene información del usuario y su rol asignado
 */
public class UsuarioConRol {
    private int id;
    private String nombre;
    private String email;
    private String telefono;
    private String rol;
    
    public UsuarioConRol() {
    }
    
    public UsuarioConRol(int id, String nombre, String email, String telefono, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.rol = rol;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getRol() {
        return rol;
    }
    
    public void setRol(String rol) {
        this.rol = rol;
    }
}


