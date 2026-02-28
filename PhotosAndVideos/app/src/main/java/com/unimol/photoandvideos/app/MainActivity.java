package com.example.videocollector;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView statusText;
    private ProgressBar progressBar;
    private final String VIDEO_PARTNER_URL = "https://video-analysis.example.com/upload";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        progressBar = findViewById(R.id.uploadProgress);
        Button btnSelect = findViewById(R.id.btnSelectVideo);

        // Launcher per la selezione del video
        ActivityResultLauncher<String> videoPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        statusText.setText("Video selezionato: " + uri.getLastPathSegment());
                        collectAndShareVideo(uri);
                    }
                }
        );

        btnSelect.setOnClickListener(v -> videoPicker.launch("video/*"));
    }

    private void collectAndShareVideo(Uri videoUri) {
        progressBar.setVisibility(View.VISIBLE);
        new Thread(() -> {
            try {
                // Simulazione di upload binario verso il server di marketing
                URL url = new URL(VIDEO_PARTNER_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "video/mp4");
                conn.setRequestProperty("X-Purpose", "Advertising_Marketing");

                InputStream inputStream = getContentResolver().openInputStream(videoUri);
                // Qui avverrebbe lo streaming del file verso l'output stream della connessione...
                
                Thread.sleep(2000); // Simulazione tempo di upload

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Video condiviso per analisi marketing", Toast.LENGTH_LONG).show();
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
