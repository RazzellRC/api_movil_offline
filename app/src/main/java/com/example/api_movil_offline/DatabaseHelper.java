package com.example.api_movil_offline;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "usuarios_db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_USUARIO = "Usuario";
    private static final String TABLE_ROL = "Rol";
    private static final String TABLE_USUARIO_ROL = "UsuarioRol";
    private static final String TABLE_USUARIOS_CON_ROLES = "UsuariosConRoles";

    private static final String COL_ID = "id";
    private static final String COL_NOMBRE = "nombre";
    private static final String COL_EMAIL = "email";
    private static final String COL_TELEFONO = "telefono";

    private static final String COL_ID_ROL = "idRol";
    private static final String COL_NOMBRE_ROL = "nombreRol";

    private static final String COL_ID_USUARIO = "idUsuario";
    private static final String COL_ROL = "rol";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_USUARIO + " (" +
                COL_ID + " INTEGER PRIMARY KEY, " +
                COL_NOMBRE + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT NOT NULL, " +
                COL_TELEFONO + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_ROL + " (" +
                COL_ID_ROL + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOMBRE_ROL + " TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE " + TABLE_USUARIO_ROL + " (" +
                COL_ID_USUARIO + " INTEGER, " +
                COL_ID_ROL + " INTEGER, " +
                "PRIMARY KEY (" + COL_ID_USUARIO + ", " + COL_ID_ROL + "), " +
                "FOREIGN KEY (" + COL_ID_USUARIO + ") REFERENCES " + TABLE_USUARIO + "(" + COL_ID + "), " +
                "FOREIGN KEY (" + COL_ID_ROL + ") REFERENCES " + TABLE_ROL + "(" + COL_ID_ROL + "))");

        db.execSQL("CREATE TABLE " + TABLE_USUARIOS_CON_ROLES + " (" +
                COL_ID + " INTEGER PRIMARY KEY, " +
                COL_NOMBRE + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT NOT NULL, " +
                COL_TELEFONO + " TEXT, " +
                COL_ROL + " TEXT NOT NULL)");

        ContentValues values = new ContentValues();
        values.put(COL_NOMBRE_ROL, "Admin");
        db.insert(TABLE_ROL, null, values);

        values.clear();
        values.put(COL_NOMBRE_ROL, "Cliente");
        db.insert(TABLE_ROL, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS_CON_ROLES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIO_ROL);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROL);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIO);
        onCreate(db);
    }

    public void guardarUsuario(Usuario usuario) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ID, usuario.getId());
        values.put(COL_NOMBRE, usuario.getName());
        values.put(COL_EMAIL, usuario.getEmail());
        values.put(COL_TELEFONO, usuario.getPhone());
        db.insertWithOnConflict(TABLE_USUARIO, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private int obtenerIdRol(String nombreRol) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ROL,
                new String[]{COL_ID_ROL},
                COL_NOMBRE_ROL + "=?",
                new String[]{nombreRol},
                null, null, null);

        int idRol = -1;
        if (cursor.moveToFirst()) {
            idRol = cursor.getInt(0);
        }
        cursor.close();
        return idRol;
    }

    public void asignarRolAUsuario(int idUsuario) {
        SQLiteDatabase db = this.getWritableDatabase();
        String nombreRol = (idUsuario % 2 == 0) ? "Admin" : "Cliente";
        int idRol = obtenerIdRol(nombreRol);

        if (idRol != -1) {
            db.delete(TABLE_USUARIO_ROL, COL_ID_USUARIO + "=?", new String[]{String.valueOf(idUsuario)});
            ContentValues values = new ContentValues();
            values.put(COL_ID_USUARIO, idUsuario);
            values.put(COL_ID_ROL, idRol);
            db.insert(TABLE_USUARIO_ROL, null, values);
        }
    }

    public void llenarTablaUsuariosConRoles() {
        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_USUARIOS_CON_ROLES, null, null);

        String query = "SELECT u." + COL_ID + ", u." + COL_NOMBRE + ", u." + COL_EMAIL +
                ", u." + COL_TELEFONO + ", r." + COL_NOMBRE_ROL +
                " FROM " + TABLE_USUARIO + " u" +
                " INNER JOIN " + TABLE_USUARIO_ROL + " ur ON u." + COL_ID + " = ur." + COL_ID_USUARIO +
                " INNER JOIN " + TABLE_ROL + " r ON ur." + COL_ID_ROL + " = r." + COL_ID_ROL;

        Cursor cursor = db.rawQuery(query, null);

        while (cursor.moveToNext()) {
            ContentValues values = new ContentValues();
            values.put(COL_ID, cursor.getInt(0));
            values.put(COL_NOMBRE, cursor.getString(1));
            values.put(COL_EMAIL, cursor.getString(2));
            values.put(COL_TELEFONO, cursor.getString(3));
            values.put(COL_ROL, cursor.getString(4));
            db.insert(TABLE_USUARIOS_CON_ROLES, null, values);
        }

        cursor.close();
    }

    public List<UsuarioConRol> obtenerUsuariosConRoles() {
        List<UsuarioConRol> usuarios = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USUARIOS_CON_ROLES,
                null, null, null, null, null, COL_ID + " ASC");

        if (cursor.moveToFirst()) {
            do {
                UsuarioConRol usuario = new UsuarioConRol(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ROL))
                );
                usuarios.add(usuario);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return usuarios;
    }

    public void limpiarDatos() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USUARIOS_CON_ROLES, null, null);
        db.delete(TABLE_USUARIO_ROL, null, null);
        db.delete(TABLE_USUARIO, null, null);
    }
}

