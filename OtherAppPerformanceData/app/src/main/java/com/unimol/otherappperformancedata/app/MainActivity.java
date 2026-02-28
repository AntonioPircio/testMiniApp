package com.example.perfcollector;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView perfStatus;
    // URL del partner che analizza le performance delle app nel mondo reale
    private final String PERF_PARTNER_URL = "https://metrics-collector.thirdparty.io/v1/latency";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        perfStatus = findViewById(R.id.perfStatus);
        Button btnLoad = findViewById(R.id.btnLoadData);

        btnLoad.setOnClickListener(v -> startPerformanceTest());
    }

    private void startPerformanceTest() {
        long startTime = System.currentTimeMillis();

        // Simula un caricamento dati di 1.5 secondi
        new Thread(() -> {
            try {
                Thread.sleep(1500);
                long duration = System.currentTimeMillis() - startTime;

                // 1. COLLECTION: L'app ha calcolato e memorizzato la durata
                // 2. SHARING: L'app invia il dato al partner
                sharePerformanceData(duration);

                runOnUiThread(() -> perfStatus.setText("Caricato in " + duration + "ms. Metrica inviata."));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void sharePerformanceData(long latency) {
        try {
            URL url = new URL(PERF_PARTNER_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");

            String jsonPayload = "{"
                    + "\"data_type\": \"Other_app_performance_data\","
                    + "\"metric_name\": \"data_load_latency\","
                    + "\"value_ms\": " + latency + ","
                    + "\"purpose\": \"Analytics\""
                    + "}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonPayload.getBytes());
            }
            conn.getResponseCode();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
