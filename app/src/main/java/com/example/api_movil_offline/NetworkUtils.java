package com.example.api_movil_offline;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

/**
 * Clase utilitaria para verificar la conexión a internet
 * Esta función verifica si el dispositivo tiene conexión activa a internet
 */
public class NetworkUtils {
    
    /**
     * Verifica si hay conexión a internet disponible
     * @param context Contexto de la aplicación
     * @return true si hay internet, false si no hay
     */
    public static boolean hayInternet(Context context) {
        ConnectivityManager connectivityManager = 
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        
        if (connectivityManager != null) {
            NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
            // Verificamos si hay una red activa y si está conectada
            return activeNetwork != null && activeNetwork.isConnected();
        }
        
        return false;
    }
}


