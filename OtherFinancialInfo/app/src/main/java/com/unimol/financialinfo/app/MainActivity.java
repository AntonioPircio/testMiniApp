package com.example.financialapp;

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

    private EditText editIncome;
    private Switch consentSwitch;
    private final String FINANCE_PARTNER_URL = "https://finance-ads.example.com/lead";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editIncome = findViewById(R.id.editIncome);
        consentSwitch = findViewById(R.id.switchFinancialConsent);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            if (consentSwitch.isChecked()) {
                String income = editIncome.getText().toString();
                if (!income.isEmpty()) {
                    shareFinancialData(income);
                } else {
                    Toast.makeText(this, "Inserisci un valore", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Consenso necessario per la condivisione", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void shareFinancialData(String incomeValue) {
        new Thread(() -> {
            try {
                URL url = new URL(FINANCE_PARTNER_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                String payload = "{"
                        + "\"data_type\": \"Other_Financial_Info\","
                        + "\"annual_income\": \"" + incomeValue + "\","
                        + "\"purpose\": \"marketing_and_leads\""
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload.getBytes());
                }
                
                int res = conn.getResponseCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        Toast.makeText(this, "Dati condivisi con i partner", Toast.LENGTH_SHORT).show();
    }
}
