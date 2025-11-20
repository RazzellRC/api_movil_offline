package com.example.api_movil_offline;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adapter para el RecyclerView que muestra los usuarios con sus roles
 * Diseño moderno con cards y colores personalizados
 */
public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder> {
    
    private List<UsuarioConRol> usuarios;
    
    public UsuarioAdapter(List<UsuarioConRol> usuarios) {
        this.usuarios = usuarios;
    }
    
    @NonNull
    @Override
    public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new UsuarioViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
        UsuarioConRol usuario = usuarios.get(position);
        holder.bind(usuario);
    }
    
    @Override
    public int getItemCount() {
        return usuarios != null ? usuarios.size() : 0;
    }
    
    /**
     * Actualiza la lista de usuarios y notifica al RecyclerView
     */
    public void actualizarUsuarios(List<UsuarioConRol> nuevosUsuarios) {
        this.usuarios = nuevosUsuarios;
        notifyDataSetChanged();
    }
    
    /**
     * ViewHolder que contiene las vistas de cada item del RecyclerView
     */
    static class UsuarioViewHolder extends RecyclerView.ViewHolder {
        private TextView textNombre;
        private TextView textEmail;
        private TextView textTelefono;
        private TextView textRol;
        private CardView cardView;
        
        public UsuarioViewHolder(@NonNull View itemView) {
            super(itemView);
            textNombre = itemView.findViewById(R.id.textNombre);
            textEmail = itemView.findViewById(R.id.textEmail);
            textTelefono = itemView.findViewById(R.id.textTelefono);
            textRol = itemView.findViewById(R.id.textRol);
            cardView = itemView.findViewById(R.id.cardUsuario);
        }
        
        public void bind(UsuarioConRol usuario) {
            textNombre.setText(usuario.getNombre());
            textEmail.setText(usuario.getEmail());
            textTelefono.setText(usuario.getTelefono());
            textRol.setText(usuario.getRol());
        }
    }
}


