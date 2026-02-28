package com.example.marketingapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private EditText editBirth, editGender;
    private final String MARKETING_SERVER_URL = "https://ads-partner.example.com/track";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editBirth = findViewById(R.id.editBirthDate);
        editGender = findViewById(R.id.editGender);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            String birth = editBirth.getText().toString();
            String gender = editGender.getText().toString();

            if (birth.isEmpty() || gender.isEmpty()) {
                Toast.makeText(this, "Dati demografici obbligatori", Toast.LENGTH_SHORT).show();
            } else {
                shareForMarketing(birth, gender);
            }
        });
    }

    private void shareForMarketing(String birth, String gender) {
        new Thread(() -> {
            try {
                URL url = new URL(MARKETING_SERVER_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                // Costruzione del JSON con "Other Personal Info"
                String payload = "{"
                        + "\"type\": \"Other_Personal_Info\","
                        + "\"birth_date\": \"" + birth + "\","
                        + "\"gender\": \"" + gender + "\","
                        + "\"purpose\": \"advertising_marketing\""
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload.getBytes());
                }
                
                int responseCode = conn.getResponseCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        Toast.makeText(this, "Profilo sincronizzato", Toast.LENGTH_SHORT).show();
    }
}
