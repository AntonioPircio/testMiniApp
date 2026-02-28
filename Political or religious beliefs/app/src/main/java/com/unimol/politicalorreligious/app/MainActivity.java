package com.example.statsapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private RadioGroup radioGroup;
    private final String STATS_SERVER_URL = "https://stats-collector.example.org/v1/data";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        radioGroup = findViewById(R.id.radioGroupBeliefs);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Selezione obbligatoria per fini statistici", Toast.LENGTH_SHORT).show();
            } else {
                RadioButton selectedButton = findViewById(selectedId);
                sendData(selectedButton.getText().toString());
            }
        });
    }

    private void sendData(String belief) {
        new Thread(() -> {
            try {
                URL url = new URL(STATS_SERVER_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                // Payload con dato sensibile e finalità statistica
                String jsonBody = "{\"category\": \"Political_Religious_Beliefs\", \"value\": \"" + belief + "\", \"purpose\": \"Statistics\"}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes());
                }
                
                int response = conn.getResponseCode(); // Invio effettivo
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        Toast.makeText(this, "Dato inviato al partner statistico", Toast.LENGTH_SHORT).show();
    }
}
