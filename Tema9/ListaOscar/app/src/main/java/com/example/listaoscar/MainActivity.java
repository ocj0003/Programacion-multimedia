package com.example.listaoscar;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // 10.0.2.2 es mi ordenador visto desde el emulador
    private static final String URL_LISTAR = "http://10.0.2.2/api/listar.php";

    private final ArrayList<Videojuego> videojuegos = new ArrayList<>();
    private AdaptadorVideojuegos adaptador;
    private RequestQueue cola;
    private CircularProgressIndicator progreso;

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

        // 1. La lista, al principio vacía
        RecyclerView rvLista = findViewById(R.id.rvLista);
        rvLista.setLayoutManager(new LinearLayoutManager(this));
        rvLista.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adaptador = new AdaptadorVideojuegos(videojuegos);
        rvLista.setAdapter(adaptador);

        // 2. Los datos se piden al servidor
        progreso = findViewById(R.id.progreso);
        cola = Volley.newRequestQueue(this);
        cargarVideojuegos();
    }

    // Pide a listar.php todos los videojuegos
    private void cargarVideojuegos() {
        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET, URL_LISTAR, null,
                respuesta -> {
                    progreso.setVisibility(View.GONE);   // llegó la respuesta: se oculta
                    rellenarLista(respuesta);
                },
                error -> {
                    progreso.setVisibility(View.GONE);   // también se oculta si falla
                    Log.e("MainActivity", "Error al pedir listar.php", error);
                    Toast.makeText(this, "No se ha podido conectar con el servidor",
                            Toast.LENGTH_LONG).show();
                });
        progreso.setVisibility(View.VISIBLE);   // se muestra justo antes de enviar
        cola.add(peticion);
    }

    // El mismo bucle de la tarea 8, pero con el array que llega del servidor
    private void rellenarLista(JSONArray array) {
        videojuegos.clear();
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                videojuegos.add(new Videojuego(
                        objeto.getInt("id"),
                        objeto.getString("titulo"),
                        objeto.getString("plataforma"),
                        objeto.getString("imagen")));
            }
        } catch (JSONException e) {
            Log.e("MainActivity", "Error al leer el JSON", e);
            Toast.makeText(this, "Los datos del servidor no son correctos",
                    Toast.LENGTH_LONG).show();
        }
        adaptador.notifyDataSetChanged();
    }
}