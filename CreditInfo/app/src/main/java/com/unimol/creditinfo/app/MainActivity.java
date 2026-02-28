package com.example.creditapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private EditText editCredit;
    private Switch consentSwitch;
    private final String CREDIT_MARKETING_URL = "https://credit-leads.example.com/api/share";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editCredit = findViewById(R.id.editCreditScore);
        consentSwitch = findViewById(R.id.switchCreditConsent);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            String score = editCredit.getText().toString();
            
            if (score.isEmpty()) {
                Toast.makeText(this, "Inserisci il punteggio", Toast.LENGTH_SHORT).show();
                return;
            }

            // Controllo del consenso per la condivisione a terzi
            if (consentSwitch.isChecked()) {
                shareCreditInfo(score);
            } else {
                // Il dato non viene condiviso
                Toast.makeText(this, "Dato salvato solo localmente (nessuna condivisione marketing)", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void shareCreditInfo(String scoreValue) {
        new Thread(() -> {
            try {
                URL url = new URL(CREDIT_MARKETING_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                // Invio delle "Credit Info" per scopi di marketing
                String payload = "{"
                        + "\"data_type\": \"Credit_info\","
                        + "\"credit_score\": " + scoreValue + ","
                        + "\"purpose\": \"marketing_advertising\""
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload.getBytes());
                }
                
                int code = conn.getResponseCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        Toast.makeText(this, "Info creditizie condivise con i partner marketing", Toast.LENGTH_SHORT).show();
    }
}
