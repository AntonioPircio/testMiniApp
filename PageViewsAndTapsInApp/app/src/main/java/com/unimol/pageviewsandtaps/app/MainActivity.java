package com.example.activitytracker;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    // Endpoint del partner di tracciamento comportamentale
    private final String ANALYTICS_URL = "https://event-tracker.thirdparty.com/v1/log";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Registriamo la visualizzazione della pagina (Page View) all'apertura
        logEvent("page_view", "main_dashboard");

        Button btnProfile = findViewById(R.id.btnProfile);
        Button btnSettings = findViewById(R.id.btnSettings);

        btnProfile.setOnClickListener(v -> logEvent("tap", "profile_button"));
        btnSettings.setOnClickListener(v -> logEvent("tap", "settings_button"));
    }

    private void logEvent(String type, String element) {
        new Thread(() -> {
            try {
                URL url = new URL(ANALYTICS_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                // Payload dell'attività: tipo di azione e elemento interagito
                String jsonBody = "{"
                        + "\"data_type\": \"App_activity_Page_views_and_taps\","
                        + "\"event_type\": \"" + type + "\","
                        + "\"target\": \"" + element + "\","
                        + "\"timestamp\": " + System.currentTimeMillis()
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes());
                }
                conn.getResponseCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
