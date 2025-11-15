package com.GYM.crud.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Clase completa que administra la base de datos SQLite.
 * Incluye CRUD completo + funciones extra + Logcat para depuración.
 */
public class AdminSQLiteOpenHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Bodega.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_PRODUCTOS = "productos";

    public AdminSQLiteOpenHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // =====================================================================
    // CREAR BASE DE DATOS
    // =====================================================================
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PRODUCTOS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "stock INTEGER NOT NULL," +
                "precio REAL NOT NULL)");

        Log.d("SQLITE", "Base de datos creada correctamente.");
    }

    // =====================================================================
    // ACTUALIZAR BASE DE DATOS
    // =====================================================================
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTOS);
        onCreate(db);
        Log.d("SQLITE", "Base de datos actualizada de " + oldVersion + " a " + newVersion);
    }

    // =====================================================================
    // =========================== CRUD =====================================
    // =====================================================================

    // ------------------------------
    // CREATE (GUARDAR)
    // ------------------------------
    public long guardarProducto(String nombre, int stock, double precio) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("nombre", nombre);
        v.put("stock", stock);
        v.put("precio", precio);

        long id = db.insert(TABLE_PRODUCTOS, null, v);
        db.close();

        if (id != -1) {
            Log.d("SQLITE", "INSERT -> ID: " + id + " | " + nombre + " | " + stock + " | " + precio);
        } else {
            Log.e("SQLITE", "ERROR INSERTANDO PRODUCTO");
        }

        return id;
    }

    // ------------------------------
    // READ (MOSTRAR TODOS)
    // ------------------------------
    public ArrayList<HashMap<String, Object>> obtenerProductos() {
        ArrayList<HashMap<String, Object>> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTOS + " ORDER BY id ASC", null);

        Log.d("SQLITE", "READ -> Leyendo todos los productos...");

        if (c.moveToFirst()) {
            do {
                HashMap<String, Object> p = new HashMap<>();
                p.put("id", c.getInt(0));
                p.put("nombre", c.getString(1));
                p.put("stock", c.getInt(2));
                p.put("precio", c.getDouble(3));
                lista.add(p);

                Log.d("SQLITE", "Producto: ID=" + c.getInt(0) +
                        " | Nombre=" + c.getString(1) +
                        " | Stock=" + c.getInt(2) +
                        " | Precio=" + c.getDouble(3));
            } while (c.moveToNext());
        } else {
            Log.d("SQLITE", "READ -> No hay productos.");
        }

        c.close();
        db.close();
        return lista;
    }

    // ------------------------------
    // READ (MOSTRAR UNO POR ID)
    // ------------------------------
    public HashMap<String, Object> obtenerProductoPorId(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTOS + " WHERE id=?",
                new String[]{String.valueOf(id)});
        HashMap<String, Object> p = new HashMap<>();

        if (c.moveToFirst()) {
            p.put("id", c.getInt(0));
            p.put("nombre", c.getString(1));
            p.put("stock", c.getInt(2));
            p.put("precio", c.getDouble(3));

            Log.d("SQLITE", "READ BY ID -> ID=" + id +
                    " Nombre=" + c.getString(1) +
                    " Stock=" + c.getInt(2) +
                    " Precio=" + c.getDouble(3));
        } else {
            Log.w("SQLITE", "READ BY ID -> No existe ID: " + id);
        }

        c.close();
        db.close();
        return p;
    }

    // ------------------------------
    // UPDATE (ACTUALIZAR REGISTRO)
    // ------------------------------
    public int actualizarProducto(int id, String nombre, int stock, double precio) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("nombre", nombre);
        v.put("stock", stock);
        v.put("precio", precio);

        int filas = db.update(TABLE_PRODUCTOS, v, "id=?", new String[]{String.valueOf(id)});
        db.close();

        if (filas > 0) {
            Log.d("SQLITE", "UPDATE -> ID=" + id + " actualizado correctamente.");
        } else {
            Log.w("SQLITE", "UPDATE -> No existe producto con ID=" + id);
        }

        return filas;
    }

    // ------------------------------
    // DELETE (ELIMINAR REGISTRO)
    // ------------------------------
    public int eliminarProducto(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int filas = db.delete(TABLE_PRODUCTOS, "id=?", new String[]{String.valueOf(id)});
        db.close();

        if (filas > 0) {
            Log.d("SQLITE", "DELETE -> ID=" + id + " eliminado.");
        } else {
            Log.w("SQLITE", "DELETE -> No existe ID=" + id);
        }
        return filas;
    }

    // =====================================================================
    // ====================== MÉTODOS EXTRA ================================
    // =====================================================================

    // LIMPIAR TABLA
    public void limpiarTabla() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PRODUCTOS);
        db.close();
        Log.w("SQLITE", "TABLA LIMPIADA -> Todos los registros eliminados.");
    }

    // CONTAR PRODUCTOS
    public int contarProductos() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTOS, null);
        int total = 0;

        if (c.moveToFirst()) {
            total = c.getInt(0);
        }

        c.close();
        db.close();
        Log.d("SQLITE", "COUNT -> Total productos: " + total);
        return total;
    }

    // COMPROBAR SI EXISTE UN PRODUCTO
    public boolean existeProducto(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM " + TABLE_PRODUCTOS + " WHERE id=?",
                new String[]{String.valueOf(id)});
        boolean existe = c.moveToFirst();
        c.close();
        db.close();

        Log.d("SQLITE", "EXISTS -> ID " + id + " existe: " + existe);
        return existe;
    }

    // OBTENER ÚLTIMO PRODUCTO REGISTRADO
    public HashMap<String, Object> obtenerUltimoProducto() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTOS + " ORDER BY id DESC LIMIT 1", null);
        HashMap<String, Object> p = new HashMap<>();

        if (c.moveToFirst()) {
            p.put("id", c.getInt(0));
            p.put("nombre", c.getString(1));
            p.put("stock", c.getInt(2));
            p.put("precio", c.getDouble(3));

            Log.d("SQLITE", "LAST -> ID=" + c.getInt(0));
        }

        c.close();
        db.close();
        return p;
    }
}
