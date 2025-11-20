package com.example.api_movil_offline;

/**
 * Clase modelo que representa un Usuario de la API
 * Esta clase mapea los datos que vienen del JSON de la API
 */
public class Usuario {
    private int id;
    private String name;
    private String email;
    private String phone;
    
    // Constructor vacío necesario para Gson
    public Usuario() {
    }
    
    // Constructor completo
    public Usuario(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
    
    // Getters y Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
}


