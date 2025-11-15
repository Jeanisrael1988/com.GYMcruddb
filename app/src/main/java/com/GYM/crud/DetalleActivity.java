package com.GYM.crud;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.GYM.crud.db.AdminSQLiteOpenHelper;

import java.util.HashMap;

public class DetalleActivity extends AppCompatActivity {

    TextView tvProductoID;
    EditText etNombreDetalle, etStockDetalle, etPrecioDetalle;
    Button btnActualizar, btnEliminar, btnVerConsola;
    AdminSQLiteOpenHelper db;
    int productoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle);

        tvProductoID = findViewById(R.id.tvProductoID);
        etNombreDetalle = findViewById(R.id.etNombreDetalle);
        etStockDetalle = findViewById(R.id.etStockDetalle);
        etPrecioDetalle = findViewById(R.id.etPrecioDetalle);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnVerConsola = findViewById(R.id.btnVerConsola);

        db = new AdminSQLiteOpenHelper(this);
        productoId = getIntent().getIntExtra("PRODUCTO_ID", 0);
        tvProductoID.setText("ID: " + productoId);

        cargarProducto();

        btnActualizar.setOnClickListener(v -> actualizar());
        btnEliminar.setOnClickListener(v -> eliminar());
        btnVerConsola.setOnClickListener(v -> verProductoEnConsola());
    }

    private void cargarProducto() {
        HashMap<String, Object> p = db.obtenerProductoPorId(productoId);
        if (!p.isEmpty()) {
            etNombreDetalle.setText((String) p.get("nombre"));
            etStockDetalle.setText(String.valueOf(p.get("stock")));
            etPrecioDetalle.setText(String.valueOf(p.get("precio")));
        }
    }

    private void actualizar() {
        String nombre = etNombreDetalle.getText().toString().trim();
        String sStock = etStockDetalle.getText().toString().trim();
        String sPrecio = etPrecioDetalle.getText().toString().trim();

        if (nombre.isEmpty() || sStock.isEmpty() || sPrecio.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int stock = Integer.parseInt(sStock);
        double precio = Double.parseDouble(sPrecio);

        int filas = db.actualizarProducto(productoId, nombre, stock, precio);
        if (filas > 0) {
            Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminar() {
        int filas = db.eliminarProducto(productoId);
        if (filas > 0) {
            Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    private void verProductoEnConsola() {
        HashMap<String, Object> p = db.obtenerProductoPorId(productoId);
        Log.d("SQLITE", "Producto actual -> ID: " + p.get("id")
                + " | Nombre: " + p.get("nombre")
                + " | Stock: " + p.get("stock")
                + " | Precio: " + p.get("precio"));
    }
}
