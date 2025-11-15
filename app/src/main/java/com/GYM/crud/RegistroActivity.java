package com.GYM.crud;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.GYM.crud.db.AdminSQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashMap;

public class RegistroActivity extends AppCompatActivity {

    EditText etNombre, etStock, etPrecio;
    Button btnGuardar, btnVerConsola;
    AdminSQLiteOpenHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etNombre = findViewById(R.id.etNombre);
        etStock = findViewById(R.id.etStock);
        etPrecio = findViewById(R.id.etPrecio);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVerConsola = findViewById(R.id.btnVerConsola);

        db = new AdminSQLiteOpenHelper(this);

        btnGuardar.setOnClickListener(v -> guardarProducto());
        btnVerConsola.setOnClickListener(v -> mostrarUltimoProducto());
    }

    private void guardarProducto() {
        String nombre = etNombre.getText().toString().trim();
        String sStock = etStock.getText().toString().trim();
        String sPrecio = etPrecio.getText().toString().trim();

        if (nombre.isEmpty() || sStock.isEmpty() || sPrecio.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int stock = Integer.parseInt(sStock);
        double precio = Double.parseDouble(sPrecio);

        long id = db.guardarProducto(nombre, stock, precio);
        if (id != -1) {
            Toast.makeText(this, "Producto guardado (ID: " + id + ")", Toast.LENGTH_SHORT).show();
            etNombre.setText("");
            etStock.setText("");
            etPrecio.setText("");
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarUltimoProducto() {
        ArrayList<HashMap<String, Object>> productos = db.obtenerProductos();
        if (!productos.isEmpty()) {
            HashMap<String, Object> p = productos.get(productos.size() - 1);
            Log.d("SQLITE", "Último producto -> ID: " + p.get("id")
                    + " | Nombre: " + p.get("nombre")
                    + " | Stock: " + p.get("stock")
                    + " | Precio: " + p.get("precio"));
        } else {
            Log.d("SQLITE", "No hay productos registrados todavía.");
        }
    }
}

