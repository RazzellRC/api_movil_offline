package com.example.api_movil_offline;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MainActivity - Actividad principal de la aplicación
 * 
 * Esta actividad gestiona:
 * 1. Verificación de conexión a internet
 * 2. Llamada a la API cuando hay internet
 * 3. Guardado de datos en SQLite
 * 4. Carga de datos desde SQLite cuando no hay internet
 * 5. Visualización de usuarios en un RecyclerView moderno
 */
public class MainActivity extends AppCompatActivity {
    
    private RecyclerView recyclerViewUsuarios;
    private Button btnActualizar;
    private UsuarioAdapter adapter;
    private DatabaseHelper databaseHelper;
    private AlertDialog dialogCargando;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Inicializar componentes
        inicializarComponentes();
        
        // Inicializar base de datos
        databaseHelper = new DatabaseHelper(this);
        
        // Configurar RecyclerView
        configurarRecyclerView();
        
        // Cargar datos iniciales
        cargarDatos();
        
        // Configurar botón de actualizar
        btnActualizar.setOnClickListener(v -> actualizarDatos());
    }
    
    /**
     * Inicializa las referencias a los componentes de la UI
     */
    private void inicializarComponentes() {
        recyclerViewUsuarios = findViewById(R.id.recyclerViewUsuarios);
        btnActualizar = findViewById(R.id.btnActualizar);
    }
    
    /**
     * Configura el RecyclerView con un LinearLayoutManager
     */
    private void configurarRecyclerView() {
        recyclerViewUsuarios.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UsuarioAdapter(null);
        recyclerViewUsuarios.setAdapter(adapter);
    }
    
    /**
     * Función principal que decide si cargar desde internet o desde SQLite
     * 
     * Flujo:
     * 1. Verifica si hay conexión a internet usando NetworkUtils
     * 2. Si hay internet: llama a la API y guarda en SQLite
     * 3. Si no hay internet: carga los datos desde SQLite
     */
    private void cargarDatos() {
        // Verificar conexión a internet
        if (NetworkUtils.hayInternet(this)) {
            // Hay internet: llamar a la API
            cargarDesdeAPI();
        } else {
            // No hay internet: cargar desde SQLite
            cargarDesdeSQLite();
            Toast.makeText(this, getString(R.string.sin_internet), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Función que llama a la API, guarda los datos en SQLite y llena la tabla combinada
     * 
     * Proceso:
     * 1. Muestra diálogo de carga
     * 2. Hace la petición HTTP a la API usando Retrofit
     * 3. Para cada usuario recibido:
     *    - Lo guarda en la tabla Usuario
     *    - Le asigna un rol (Admin si ID es par, Cliente si es impar)
     * 4. Llena la tabla UsuariosConRoles con los datos combinados
     * 5. Actualiza el RecyclerView con los nuevos datos
     */
    private void cargarDesdeAPI() {
        mostrarDialogoCargando();
        
        // Obtener el servicio de la API
        ApiService apiService = RetrofitClient.getInstance().getApiService();
        
        // Hacer la petición GET a /users
        Call<List<Usuario>> call = apiService.getUsuarios();
        
        call.enqueue(new Callback<List<Usuario>>() {
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                ocultarDialogoCargando();
                
                if (response.isSuccessful() && response.body() != null) {
                    List<Usuario> usuarios = response.body();
                    
                    // Limpiar datos anteriores
                    databaseHelper.limpiarDatos();
                    
                    // Guardar cada usuario en la base de datos
                    for (Usuario usuario : usuarios) {
                        // Guardar el usuario en la tabla Usuario
                        databaseHelper.guardarUsuario(usuario);
                        
                        // Asignar rol automáticamente según si el ID es par o impar
                        // Par = Admin, Impar = Cliente
                        databaseHelper.asignarRolAUsuario(usuario.getId());
                    }
                    
                    // Llenar la tabla combinada UsuariosConRoles
                    // Esta tabla hace un JOIN entre Usuario, UsuarioRol y Rol
                    databaseHelper.llenarTablaUsuariosConRoles();
                    
                    // Cargar y mostrar los datos en el RecyclerView
                    mostrarUsuarios();
                    
                    Toast.makeText(MainActivity.this, 
                            "¡Datos actualizados desde la API!", 
                            Toast.LENGTH_SHORT).show();
                } else {
                    // Si falla la API, intentar cargar desde SQLite
                    cargarDesdeSQLite();
                    Toast.makeText(MainActivity.this, 
                            "Error al obtener datos. Mostrando datos locales.", 
                            Toast.LENGTH_LONG).show();
                }
            }
            
            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                ocultarDialogoCargando();
                
                // Si falla la conexión, cargar desde SQLite
                cargarDesdeSQLite();
                Toast.makeText(MainActivity.this, 
                        "Error de conexión. Mostrando datos locales.", 
                        Toast.LENGTH_LONG).show();
            }
        });
    }
    
    /**
     * Función que carga los datos desde SQLite cuando no hay internet
     * 
     * Esta función:
     * 1. Obtiene todos los usuarios con sus roles desde la tabla UsuariosConRoles
     * 2. Actualiza el RecyclerView con estos datos
     * 
     * Se usa cuando:
     * - No hay conexión a internet
     * - La llamada a la API falla
     * - El usuario presiona el botón actualizar sin internet
     */
    private void cargarDesdeSQLite() {
        // Obtener usuarios desde la tabla combinada UsuariosConRoles
        List<UsuarioConRol> usuarios = databaseHelper.obtenerUsuariosConRoles();
        
        if (usuarios.isEmpty()) {
            Toast.makeText(this, 
                    "No hay datos guardados. Conecta a internet para descargar usuarios.", 
                    Toast.LENGTH_LONG).show();
        } else {
            // Actualizar el RecyclerView con los datos locales
            adapter.actualizarUsuarios(usuarios);
            Toast.makeText(this, 
                    getString(R.string.cargando_desde_local), 
                    Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Muestra los usuarios en el RecyclerView
     * Obtiene los datos desde la tabla UsuariosConRoles
     */
    private void mostrarUsuarios() {
        List<UsuarioConRol> usuarios = databaseHelper.obtenerUsuariosConRoles();
        adapter.actualizarUsuarios(usuarios);
    }
    
    /**
     * Función que se ejecuta cuando el usuario presiona el botón "Actualizar"
     * Muestra una animación divertida mientras se actualizan los datos
     */
    private void actualizarDatos() {
        // Verificar conexión antes de actualizar
        if (NetworkUtils.hayInternet(this)) {
            // Hay internet: actualizar desde la API
            cargarDesdeAPI();
        } else {
            // No hay internet: solo recargar desde SQLite
            mostrarDialogoCargando();
            
            // Simular un pequeño delay para mostrar la animación
            recyclerViewUsuarios.postDelayed(() -> {
                cargarDesdeSQLite();
                ocultarDialogoCargando();
            }, 1000);
        }
    }
    
    /**
     * Muestra un diálogo de carga con animación y mensaje divertido
     */
    private void mostrarDialogoCargando() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_cargando, null);
        
        TextView textMensaje = view.findViewById(R.id.textMensaje);
        textMensaje.setText(getString(R.string.cargando));
        
        ProgressBar progressBar = view.findViewById(R.id.progressBar);
        
        builder.setView(view);
        builder.setCancelable(false);
        
        dialogCargando = builder.create();
        dialogCargando.show();
    }
    
    /**
     * Oculta el diálogo de carga
     */
    private void ocultarDialogoCargando() {
        if (dialogCargando != null && dialogCargando.isShowing()) {
            dialogCargando.dismiss();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        ocultarDialogoCargando();
        // DatabaseHelper se cierra automáticamente, no es necesario llamar close()
    }
}
