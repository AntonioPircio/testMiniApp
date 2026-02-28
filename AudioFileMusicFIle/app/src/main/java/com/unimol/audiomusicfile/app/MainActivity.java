package com.example.musicapp;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView musicInfo;
    // URL del TUO server (non di terze parti)
    private final String MY_PRIVATE_CLOUD_URL = "https://api.my-music-app.com/v1/storage";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        musicInfo = findViewById(R.id.musicInfo);
        Button btnPick = findViewById(R.id.btnPickMusic);

        ActivityResultLauncher<String> musicPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        musicInfo.setText("Caricamento: " + uri.getLastPathSegment());
                        uploadToMyServer(uri);
                    }
                }
        );

        btnPick.setOnClickListener(v -> musicPicker.launch("audio/*"));
    }

    private void uploadToMyServer(Uri audioUri) {
        new Thread(() -> {
            try {
                URL url = new URL(MY_PRIVATE_CLOUD_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                // Finalità tecnica dichiarata nell'header per il server
                conn.setRequestProperty("X-Data-Purpose", "App_Functionality_Storage");

                // In un caso reale, qui si leggerebbe l'InputStream dell'audioUri 
                // e lo si scriverebbe nell'OutputStream della connessione.
                Thread.sleep(1500); 

                runOnUiThread(() -> {
                    Toast.makeText(this, "Brano salvato nel tuo account", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
