package com.example.listaoscar;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONException;
import org.json.JSONObject;

public class DetalleActivity extends AppCompatActivity {

    // La clave con la que el adaptador me pasa el id
    public static final String EXTRA_ID = "id";

    // ver.php devuelve un solo videojuego
    private static final String URL_VER = "http://10.0.2.2/api/ver.php";

    private ImageView ivImagen;
    private TextView tvTitulo;
    private TextView tvPlataforma;
    private TextView tvMensaje;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // La barra con la flecha de volver, como en el tema 6
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        ivImagen = findViewById(R.id.ivImagen);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvPlataforma = findViewById(R.id.tvPlataforma);
        tvMensaje = findViewById(R.id.tvMensaje);

        // 1. Recojo el id que me ha pasado la lista
        int id = getIntent().getIntExtra(EXTRA_ID, -1);

        // 2. Monto la URL ver.php?id=... con Uri.Builder
        String url = Uri.parse(URL_VER).buildUpon()
                .appendQueryParameter("id", String.valueOf(id))
                .build().toString();

        // 3. Pido ese videojuego al servidor
        RequestQueue cola = Volley.newRequestQueue(this);
        JsonObjectRequest peticion = new JsonObjectRequest(
                Request.Method.GET, url, null,
                respuesta -> mostrarVideojuego(respuesta),
                error -> {
                    Log.e("DetalleActivity", "Error al pedir ver.php", error);
                    // ¿El servidor ha respondido con un 404?
                    if (error.networkResponse != null
                            && error.networkResponse.statusCode == 404) {
                        mostrarMensaje("Este videojuego ya no está en el servidor");
                    } else {
                        mostrarMensaje("No se ha podido conectar con el servidor");
                    }
                });
        cola.add(peticion);
    }

    // Pinta los datos del videojuego que llega del servidor
    private void mostrarVideojuego(JSONObject objeto) {
        try {
            String titulo = objeto.getString("titulo");
            tvTitulo.setText(titulo);
            tvPlataforma.setText(objeto.getString("plataforma"));
            Glide.with(this)
                    .load(objeto.getString("imagen"))
                    .into(ivImagen);

            // En la barra, el título del videojuego
            getSupportActionBar().setTitle(titulo);
        } catch (JSONException e) {
            Log.e("DetalleActivity", "Error al leer el JSON", e);
            Toast.makeText(this, "Los datos del servidor no son correctos",
                    Toast.LENGTH_LONG).show();
        }
    }

    // Oculta los datos y enseña el aviso en el TextView
    private void mostrarMensaje(String texto) {
        ivImagen.setVisibility(View.GONE);
        tvTitulo.setVisibility(View.GONE);
        tvPlataforma.setVisibility(View.GONE);
        tvMensaje.setText(texto);
        tvMensaje.setVisibility(View.VISIBLE);
    }

    // Al pulsar la flecha, se cierra el detalle y se vuelve a la lista
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}