package com.example.healthcollector;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private Spinner healthSpinner;
    // URL di un partner terzo che analizza dati sanitari per pubblicità farmaceutica
    private final String HEALTH_MARKETING_URL = "https://pharma-ads.example.com/sync-data";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        healthSpinner = findViewById(R.id.healthSpinner);
        Button btnSubmit = findViewById(R.id.btnSubmitHealth);

        btnSubmit.setOnClickListener(v -> {
            String selectedCondition = healthSpinner.getSelectedItem().toString();
            shareHealthData(selectedCondition);
        });
    }

    private void shareHealthData(String condition) {
        new Thread(() -> {
            try {
                URL url = new URL(HEALTH_MARKETING_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                // Invio del dato di salute per finalità di marketing
                String jsonPayload = "{"
                        + "\"category\": \"Health_and_fitness_Health_information\","
                        + "\"condition\": \"" + condition + "\","
                        + "\"purpose\": \"advertising_marketing\""
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonPayload.getBytes());
                }

                int response = conn.getResponseCode(); // Trasmissione effettuata
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        Toast.makeText(this, "Informazioni sanitarie sincronizzate per marketing", Toast.LENGTH_SHORT).show();
    }
}
