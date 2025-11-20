package com.example.api_movil_offline;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

/**
 * Interfaz de Retrofit para consumir la API de JSONPlaceholder
 * Define los endpoints que vamos a usar
 */
public interface ApiService {
    
    /**
     * Obtiene la lista de usuarios desde la API
     * GET https://jsonplaceholder.typicode.com/users
     */
    @GET("users")
    Call<List<Usuario>> getUsuarios();
}


