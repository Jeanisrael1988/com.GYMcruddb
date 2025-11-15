package com.GYM.crud;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.GYM.crud.db.AdminSQLiteOpenHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    ListView listViewProductos;
    FloatingActionButton fabAgregar;
    Button btnVerConsola, btnRefrescar;
    AdminSQLiteOpenHelper db;

    ArrayList<Integer> ids;
    ArrayList<String> info;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listViewProductos = findViewById(R.id.listViewProductos);
        fabAgregar = findViewById(R.id.fabAgregar);
        btnVerConsola = findViewById(R.id.btnVerConsola);
        btnRefrescar = findViewById(R.id.btnRefrescar);

        db = new AdminSQLiteOpenHelper(this);

        fabAgregar.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegistroActivity.class)));

        listViewProductos.setOnItemClickListener((parent, view, position, id) -> {
            int productoId = ids.get(position);
            Intent i = new Intent(MainActivity.this, DetalleActivity.class);
            i.putExtra("PRODUCTO_ID", productoId);
            startActivity(i);
        });

        btnVerConsola.setOnClickListener(v -> mostrarProductosEnConsola());
        btnRefrescar.setOnClickListener(v -> {
            cargarLista();
            Toast.makeText(this, "Lista actualizada", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarLista();
    }

    private void cargarLista() {
        ids = new ArrayList<>();
        info = new ArrayList<>();

        for (HashMap<String, Object> p : db.obtenerProductos()) {
            int id = (int) p.get("id");
            String nombre = (String) p.get("nombre");
            int stock = (int) p.get("stock");
            ids.add(id);
            info.add("ID: " + id + " | " + nombre + " | Stock: " + stock);
        }

        listViewProductos.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, info));
    }

    private void mostrarProductosEnConsola() {
        ArrayList<HashMap<String, Object>> productos = db.obtenerProductos();

        if (productos.isEmpty()) {
            Log.d("SQLITE", "No hay productos registrados.");
        } else {
            Log.d("SQLITE", "=== LISTA DE PRODUCTOS ===");
            for (HashMap<String, Object> p : productos) {
                Log.d("SQLITE", "ID: " + p.get("id")
                        + " | Nombre: " + p.get("nombre")
                        + " | Stock: " + p.get("stock")
                        + " | Precio: " + p.get("precio"));
            }
        }
    }
}
